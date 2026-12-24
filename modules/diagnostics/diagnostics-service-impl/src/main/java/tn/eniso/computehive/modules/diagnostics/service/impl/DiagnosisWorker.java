package tn.eniso.computehive.modules.diagnostics.service.impl;

import tn.eniso.computehive.core.infra.exception.ConflictException;
import tn.eniso.computehive.extensions.llm.api.LlmAnswer;
import tn.eniso.computehive.extensions.llm.api.LlmClient;
import tn.eniso.computehive.extensions.llm.api.LlmUnavailableException;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.service.impl.entity.DiagnosisCrudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.SmartLifecycle;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Appelle le modèle sur son propre fil, hors transaction, pour ne bloquer aucune autre tâche périodique. */
@Component
public class DiagnosisWorker implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisWorker.class);

    private final DiagnosisCrudService diagnoses;
    private final PromptBuilder prompts;
    private final AnswerParser parser;
    private final LlmClient llm;
    private final DiagnosticsProperties properties;
    private final Clock clock;
    private ScheduledExecutorService executor;

    public DiagnosisWorker(DiagnosisCrudService diagnoses, PromptBuilder prompts, AnswerParser parser,
                           LlmClient llm, DiagnosticsProperties properties, ObjectProvider<Clock> clock) {
        this.diagnoses = diagnoses;
        this.prompts = prompts;
        this.parser = parser;
        this.llm = llm;
        this.properties = properties;
        this.clock = clock.getIfAvailable(Clock::systemUTC);
    }

    /** Traite au plus un diagnostic : la réservation n'est prise qu'au moment de l'appel. */
    void runOnce() {
        diagnoses.findDue(clock.instant(), 1).forEach(this::process);
    }

    private void process(Diagnosis due) {
        Diagnosis claimed;
        try {
            claimed = diagnoses.update(due.getId(), d -> d.claim(clock.instant(), properties.lease()));
        } catch (ConflictException | OptimisticLockingFailureException e) {
            return; // pris par une autre instance
        }
        Consumer<Diagnosis> result;
        try {
            LlmAnswer answer = llm.complete(prompts.build(claimed));
            AnswerParser.Parsed p = parser.parse(answer.text());
            result = d -> d.succeed(p.category(), p.cause(), p.suggestion(), answer.model(), clock.instant());
        } catch (LlmUnavailableException e) {
            log.warn("LLM unavailable for job {}: {}", claimed.getJobId(), e.getMessage());
            result = e.attempted() ? this::failAttempt
                : d -> d.postpone(clock.instant(), properties.retryDelay());
        } catch (RuntimeException e) {
            log.warn("Diagnosis of job {} failed: {}", claimed.getJobId(), e.getMessage());
            result = this::failAttempt;
        }
        diagnoses.update(claimed.getId(), result);
    }

    private void failAttempt(Diagnosis d) {
        d.failAttempt(properties.maxAttempts(), clock.instant(), properties.retryDelay());
    }

    private void runSafely() {
        try {
            runOnce();
        } catch (RuntimeException e) {
            log.error("Diagnosis pass failed; retried at the next pass", e);
        }
    }

    @Override
    public synchronized void start() {
        executor = Executors.newSingleThreadScheduledExecutor(task -> new Thread(task, "diagnosis-worker"));
        long millis = properties.pollInterval().toMillis();
        executor.scheduleWithFixedDelay(this::runSafely, millis, millis, TimeUnit.MILLISECONDS);
    }

    @Override
    public synchronized void stop() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    @Override
    public synchronized boolean isRunning() {
        return executor != null;
    }
}
