
package tn.eniso.computehive.modules.scheduling.service.impl;

import org.junit.jupiter.api.Test;

import tn.eniso.computehive.core.infra.ref.JobRef;
import tn.eniso.computehive.core.infra.ref.MachineRef;
import tn.eniso.computehive.core.service.api.interceptor.InterceptorEvent;
import tn.eniso.computehive.core.service.api.interceptor.LifecyclePhase;

import tn.eniso.computehive.extensions.broker.api.EventEnvelope;
import tn.eniso.computehive.extensions.broker.api.Subscription;

import tn.eniso.computehive.modules.scheduling.infra.Assignment;
import tn.eniso.computehive.modules.scheduling.infra.AttemptFailedEvent;
import tn.eniso.computehive.modules.scheduling.infra.ResumePoint;
import tn.eniso.computehive.modules.scheduling.service.api.SchedulingEvents;
import tn.eniso.computehive.modules.scheduling.service.impl.support.RecordingBroker;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AttemptFailedPublisherTest {

    private static final Instant NOW =
        Instant.parse("2026-12-23T12:00:00Z");

    @Test
    void publishesEventWhenAssignmentBecomesFailed() {

        RecordingBroker broker = new RecordingBroker();

        AttemptFailedPublisher publisher =
            new AttemptFailedPublisher(broker);

        AtomicReference<EventEnvelope<AttemptFailedEvent>> received =
            new AtomicReference<>();

        Subscription subscription = broker.subscribe(
            SchedulingEvents.ATTEMPT_FAILED,
            "test-diagnostics",
            received::set
        );

        try {
            Assignment assignment = Assignment.launch(
                "assignment-1",
                new JobRef("job-1", "MNIST", "MNIST_TRAIN"),
                new MachineRef("machine-1", "PC-1", "GPU"),
                1,
                ResumePoint.FROM_SCRATCH,
                "command-1",
                NOW
            );

            assignment.confirmRunning(NOW);

            Assignment previous = assignment.copy();

            assignment.fail(
                "CUDA out of memory",
                "RuntimeError: CUDA out of memory",
                NOW.plusSeconds(10)
            );

            publisher.onEvent(
                new InterceptorEvent<>(
                    LifecyclePhase.AFTER_UPDATE,
                    assignment,
                    previous
                )
            );

            assertThat(received.get()).isNotNull();

            AttemptFailedEvent payload = received.get().payload();

            assertThat(payload.jobId()).isEqualTo("job-1");
            assertThat(payload.attemptId()).isEqualTo(1);
            assertThat(payload.error()).isEqualTo("CUDA out of memory");
            assertThat(payload.logTail())
                .contains("RuntimeError: CUDA out of memory");

            assertThat(payload.failedAt())
                .isEqualTo(NOW.plusSeconds(10));

            assertThat(received.get().topic())
                .isEqualTo("scheduling.attempt-failed");

            assertThat(received.get().key())
                .isEqualTo("job-1:1");

        } finally {
            subscription.close();
        }
    }

    @Test
    void doesNotPublishWhenAssignmentWasAlreadyFailed() {

        RecordingBroker broker = new RecordingBroker();

        AttemptFailedPublisher publisher =
            new AttemptFailedPublisher(broker);

        AtomicReference<EventEnvelope<AttemptFailedEvent>> received =
            new AtomicReference<>();

        broker.subscribe(
            SchedulingEvents.ATTEMPT_FAILED,
            "test-diagnostics",
            received::set
        );

        Assignment assignment = Assignment.launch(
            "assignment-2",
            new JobRef("job-2", "MNIST", "MNIST_TRAIN"),
            new MachineRef("machine-2", "PC-2", "GPU"),
            1,
            ResumePoint.FROM_SCRATCH,
            "command-2",
            NOW
        );

        assignment.fail("CUDA out of memory", "error logs", NOW);

        Assignment previous = assignment.copy();

        publisher.onEvent(
            new InterceptorEvent<>(
                LifecyclePhase.AFTER_UPDATE,
                assignment,
                previous
            )
        );

        assertThat(received.get()).isNull();
    }

    @Test
    void doesNotPublishWhenAssignmentSucceeds() {

        RecordingBroker broker = new RecordingBroker();

        AttemptFailedPublisher publisher =
            new AttemptFailedPublisher(broker);

        AtomicReference<EventEnvelope<AttemptFailedEvent>> received =
            new AtomicReference<>();

        broker.subscribe(
            SchedulingEvents.ATTEMPT_FAILED,
            "test-diagnostics",
            received::set
        );

        Assignment assignment = Assignment.launch(
            "assignment-3",
            new JobRef("job-3", "MNIST", "MNIST_TRAIN"),
            new MachineRef("machine-3", "PC-3", "GPU"),
            1,
            ResumePoint.FROM_SCRATCH,
            "command-3",
            NOW
        );

        Assignment previous = assignment.copy();

        assignment.complete(NOW.plusSeconds(10));

        publisher.onEvent(
            new InterceptorEvent<>(
                LifecyclePhase.AFTER_UPDATE,
                assignment,
                previous
            )
        );

        assertThat(received.get()).isNull();
    }
}
