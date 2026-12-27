package tn.eniso.computehive.modules.scheduling.service.impl;

import org.junit.jupiter.api.Test;
import tn.eniso.computehive.core.infra.exception.RemoteModuleUnavailableException;
import tn.eniso.computehive.modules.jobs.infra.JobInfo;
import tn.eniso.computehive.modules.jobs.infra.JobParams;
import tn.eniso.computehive.modules.jobs.infra.JobRequirements;
import tn.eniso.computehive.modules.jobs.infra.JobStatus;
import tn.eniso.computehive.modules.jobs.infra.JobSubmission;
import tn.eniso.computehive.modules.jobs.infra.JobType;
import tn.eniso.computehive.modules.scheduling.infra.agent.FinishedReport;
import tn.eniso.computehive.modules.scheduling.infra.agent.FinishedReport.Outcome;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Contraintes transmises à l'agent, résultats vérifiés et limite de réattributions. */
class HardeningScenariosTest {

    private static final String SHA = "a".repeat(64);

    private final SchedulingFixture f = new SchedulingFixture();

    @Test
    void theLaunchCarriesTheGpuIndexAndRuntimeLimit() {
        String pc = f.connectGpuAgent("a");
        f.jobs.submit(new JobSubmission(SchedulingFixture.HAROUN, "mnist", JobType.MNIST_TRAIN,
                new JobParams(10, 0.01, 64), new JobRequirements(true, 4_096, null, 3_600)));

        f.placement.placeWaitingJobs();

        assertThat(f.lastLaunch(pc).gpuIndices()).containsExactly(0);
        assertThat(f.lastLaunch(pc).maxRuntimeSeconds()).isEqualTo(3_600);
    }

    @Test
    void aVerifiedResultIsRecordedOnTheJob() {
        String pc = f.connectGpuAgent("a");
        JobInfo job = f.submitGpuJob();
        f.placement.placeWaitingJobs();
        f.fileStore.add(SHA, 42);

        f.scheduling.reportFinished(pc, f.messageId(), succeeded(job, 42));

        JobInfo done = f.jobs.findById(job.id()).orElseThrow();
        assertThat(done.status()).isEqualTo(JobStatus.DONE);
        assertThat(done.result().sha256()).isEqualTo(SHA);
        assertThat(done.result().sizeBytes()).isEqualTo(42);
    }

    @Test
    void aResultThatWasNeverUploadedFailsTheJob() {
        String pc = f.connectGpuAgent("a");
        JobInfo job = f.submitGpuJob();
        f.placement.placeWaitingJobs();

        f.scheduling.reportFinished(pc, f.messageId(), succeeded(job, 42));

        JobInfo failed = f.jobs.findById(job.id()).orElseThrow();
        assertThat(failed.status()).isEqualTo(JobStatus.FAILED);
        assertThat(failed.failureReason()).contains("never uploaded");
    }

    @Test
    void duringAStorageOutageTheMessageIsKeptForLater() {
        String pc = f.connectGpuAgent("a");
        JobInfo job = f.submitGpuJob();
        f.placement.placeWaitingJobs();
        f.fileStore.add(SHA, 42);
        f.fileStore.down(true);
        String message = f.messageId();

        assertThatThrownBy(() -> f.scheduling.reportFinished(pc, message, succeeded(job, 42)))
                .isInstanceOf(RemoteModuleUnavailableException.class);

        f.fileStore.down(false);
        f.scheduling.reportFinished(pc, message, succeeded(job, 42));
        assertThat(f.jobs.findById(job.id()).orElseThrow().status()).isEqualTo(JobStatus.DONE);
    }

    @Test
    void aJobLostTooOftenFails() {
        String pc = f.connectGpuAgent("a");
        JobInfo job = f.submitGpuJob();
        for (int attempt = 1; attempt <= 4; attempt++) {
            assertThat(f.placement.placeWaitingJobs()).isEqualTo(1);
            f.scheduling.reportFinished(pc, f.messageId(),
                    new FinishedReport(job.id(), attempt, Outcome.INTERRUPTED, null, null, 0));
        }

        assertThat(f.placement.placeWaitingJobs()).isZero();

        JobInfo failed = f.jobs.findById(job.id()).orElseThrow();
        assertThat(failed.status()).isEqualTo(JobStatus.FAILED);
        assertThat(failed.failureReason()).contains("4 lost attempts");
        assertThat(f.agents.launches(pc)).hasSize(4);
    }

    private static FinishedReport succeeded(JobInfo job, long size) {
        return new FinishedReport(job.id(), 1, Outcome.SUCCEEDED, 0.98, null, 10, null, SHA, SHA, size);
    }
}
