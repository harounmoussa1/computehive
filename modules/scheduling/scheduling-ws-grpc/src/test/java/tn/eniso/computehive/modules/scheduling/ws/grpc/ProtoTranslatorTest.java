package tn.eniso.computehive.modules.scheduling.ws.grpc;

import org.junit.jupiter.api.Test;
import tn.eniso.computehive.contracts.worker.v1.Finished;
import tn.eniso.computehive.contracts.worker.v1.GpuInfo;
import tn.eniso.computehive.contracts.worker.v1.GpuSample;
import tn.eniso.computehive.contracts.worker.v1.Heartbeat;
import tn.eniso.computehive.contracts.worker.v1.LaunchJob;
import tn.eniso.computehive.contracts.worker.v1.Outcome;
import tn.eniso.computehive.contracts.worker.v1.Register;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentCommand;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentHeartbeat;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentHello;
import tn.eniso.computehive.modules.scheduling.infra.agent.FinishedReport;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProtoTranslatorTest {

    @Test
    void registerKeepsTheSystemAndGpuDetails() {
        AgentHello hello = ProtoTranslator.toHello(Register.newBuilder()
                .setAgentId("a").setName("pc").setOs("linux")
                .addGpus(GpuInfo.newBuilder().setIndex(1).setName("RTX").setMemoryTotalMb(8_000)
                        .setDriverVersion("550").setCudaVersion("12.4"))
                .build());

        assertThat(hello.os()).isEqualTo("linux");
        assertThat(hello.gpu().index()).isEqualTo(1);
        assertThat(hello.gpu().driverVersion()).isEqualTo("550");
        assertThat(hello.gpu().cudaVersion()).isEqualTo("12.4");
    }

    @Test
    void heartbeatCarriesCpuRamAndTemperature() {
        AgentHeartbeat heartbeat = ProtoTranslator.toHeartbeat(Heartbeat.newBuilder()
                .setCpuPercent(130).setRamFreeMb(2_048)
                .addGpus(GpuSample.newBuilder().setMemoryFreeMb(100).setTemperatureC(71))
                .build());

        assertThat(heartbeat.cpuPercent()).isEqualTo(100.0);
        assertThat(heartbeat.ramFreeMb()).isEqualTo(2_048);
        assertThat(heartbeat.gpuTemperatureC()).isEqualTo(71);
    }

    @Test
    void finishedCarriesTheResultOnlyOnSuccess() {
        Finished.Builder finished = Finished.newBuilder().setJobId("j").setAttemptId(1)
                .setResultKey("a".repeat(64)).setResultSha256("a".repeat(64)).setResultSizeBytes(7);

        FinishedReport success = ProtoTranslator.toFinished(finished.setOutcome(Outcome.SUCCEEDED).build());
        FinishedReport failure = ProtoTranslator.toFinished(finished.setOutcome(Outcome.FAILED).build());

        assertThat(success.resultSizeBytes()).isEqualTo(7);
        assertThat(success.resultKey()).isEqualTo("a".repeat(64));
        assertThat(failure.hasResult()).isFalse();
    }

    @Test
    void launchCarriesGpuIndicesAndRuntimeLimit() {
        LaunchJob launch = ProtoTranslator.toProto(new AgentCommand.LaunchJob("c", "j", 1, "MNIST_TRAIN", 1, 0.1, 8,
                0, null, null, null, null, List.of(), List.of(2), 60)).getLaunch();

        assertThat(launch.getGpuIndicesList()).containsExactly(2);
        assertThat(launch.getMaxRuntimeSeconds()).isEqualTo(60);
    }
}
