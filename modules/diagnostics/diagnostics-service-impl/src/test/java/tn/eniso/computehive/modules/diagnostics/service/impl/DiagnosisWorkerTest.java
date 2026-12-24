package tn.eniso.computehive.modules.diagnostics.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import tn.eniso.computehive.core.service.api.interceptor.InterceptorDispatcher;
import tn.eniso.computehive.core.service.api.interceptor.LifecyclePhase;
import tn.eniso.computehive.extensions.llm.api.LlmAnswer;
import tn.eniso.computehive.extensions.llm.api.LlmClient;
import tn.eniso.computehive.extensions.llm.api.LlmUnavailableException;
import tn.eniso.computehive.modules.diagnostics.dal.api.DiagnosisRepository;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisCategory;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisStatus;
import tn.eniso.computehive.modules.diagnostics.service.impl.entity.DiagnosisCrudService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class DiagnosisWorkerTest {

    private final Map<String, Diagnosis> rows = new HashMap<>();
    private final DiagnosisCrudService diagnoses = new DiagnosisCrudService(repository(), noInterceptors());
    private final DiagnosticsProperties properties = new DiagnosticsProperties(
        Duration.ofSeconds(5), 3, Duration.ZERO, Duration.ofMinutes(10), 8192);

    @Test
    void storesTheAnswerOfTheModel() {
        Diagnosis d = pending();

        worker(request -> new LlmAnswer(
            "{\"category\":\"DATA\",\"cause\":\"c\",\"suggestion\":\"s\"}", "fake")).runOnce();

        assertThat(rows.get(d.getId()).getStatus()).isEqualTo(DiagnosisStatus.DONE);
        assertThat(rows.get(d.getId()).getCategory()).isEqualTo(DiagnosisCategory.DATA);
    }

    @Test
    void becomesUnavailableAfterThreeFailures() {
        Diagnosis d = pending();
        DiagnosisWorker worker = worker(request -> {
            throw new LlmUnavailableException("down", true, null);
        });

        for (int i = 0; i < 3; i++) {
            worker.runOnce();
        }

        assertThat(rows.get(d.getId()).getStatus()).isEqualTo(DiagnosisStatus.UNAVAILABLE);
    }

    @Test
    void hidesSecrets() {
        assertThat(LogSanitizer.clean("password=abc123")).isEqualTo("password=***");
        assertThat(LogSanitizer.clean("db postgres://bob:abc@host/x")).isEqualTo("db postgres://***");
        assertThat(LogSanitizer.clean("CUDA out of memory")).isEqualTo("CUDA out of memory");
    }

    private Diagnosis pending() {
        Instant past = Instant.now().minusSeconds(60);
        return diagnoses.create(Diagnosis.open("job-1", 1, "boom", "logs", past, past));
    }

    private DiagnosisWorker worker(LlmClient llm) {
        return new DiagnosisWorker(diagnoses, new PromptBuilder(properties), new AnswerParser(), llm,
            properties, new StaticListableBeanFactory().getBeanProvider(Clock.class));
    }

    private DiagnosisRepository repository() {
        return new DiagnosisRepository() {
            @Override
            public Diagnosis save(Diagnosis d) {
                rows.put(d.getId(), d.copy());
                return d.copy();
            }

            @Override
            public Optional<Diagnosis> findById(String id) {
                return Optional.ofNullable(rows.get(id)).map(Diagnosis::copy);
            }

            @Override
            public Optional<Diagnosis> findByJobAndAttempt(String jobId, long attemptId) {
                return rows.values().stream()
                    .filter(d -> d.getJobId().equals(jobId) && d.getAttemptId() == attemptId).findFirst();
            }

            @Override
            public Optional<Diagnosis> findLatestByJob(String jobId) {
                return rows.values().stream().filter(d -> d.getJobId().equals(jobId))
                    .max(Comparator.comparingLong(Diagnosis::getAttemptId));
            }

            @Override
            public List<Diagnosis> findDue(Instant now, int limit) {
                return rows.values().stream().filter(d -> d.isDue(now)).limit(limit).map(Diagnosis::copy).toList();
            }
        };
    }

    private static InterceptorDispatcher noInterceptors() {
        return new InterceptorDispatcher() {
            @Override
            public <T> void dispatch(LifecyclePhase phase, T entity, T previous) {
            }
        };
    }
}
