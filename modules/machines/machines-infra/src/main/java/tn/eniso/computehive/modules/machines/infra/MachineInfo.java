package tn.eniso.computehive.modules.machines.infra;

import tn.eniso.computehive.core.infra.ref.MachineRef;

import java.time.Instant;

/**
 * Vue immuable d'une machine, renvoyée par la façade {@code MachinesModule}.
 * L'entité {@link Machine}, modifiable, ne sort jamais du module (whitepaper §7.1).
 */
public record MachineInfo(
        String id,
        String agentId,
        String name,
        MachineKind kind,
        MachineStatus status,
        String agentVersion,
        int cpuCores,
        long ramTotalMb,
        String gpuName,
        Long gpuMemoryTotalMb,
        Long gpuMemoryFreeMb,
        Integer gpuUtilizationPercent,
        boolean cuda,
        Instant registeredAt,
        Instant lastHeartbeat,
        String os,
        Integer gpuIndex,
        String gpuDriverVersion,
        String cudaVersion,
        Double cpuPercent,
        Long ramFreeMb,
        Integer gpuTemperatureC) {

    public MachineInfo(String id, String agentId, String name, MachineKind kind, MachineStatus status,
                       String agentVersion, int cpuCores, long ramTotalMb, String gpuName, Long gpuMemoryTotalMb,
                       Long gpuMemoryFreeMb, Integer gpuUtilizationPercent, boolean cuda, Instant registeredAt,
                       Instant lastHeartbeat) {
        this(id, agentId, name, kind, status, agentVersion, cpuCores, ramTotalMb, gpuName, gpuMemoryTotalMb,
                gpuMemoryFreeMb, gpuUtilizationPercent, cuda, registeredAt, lastHeartbeat,
                null, null, null, null, null, null, null);
    }

    public MachineRef toRef() {
        return new MachineRef(id, name, kind.name());
    }
}
