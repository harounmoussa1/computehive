package tn.eniso.computehive.modules.machines.ws.rest;

import tn.eniso.computehive.modules.machines.infra.MachineInfo;
import tn.eniso.computehive.modules.machines.infra.MachineKind;
import tn.eniso.computehive.modules.machines.infra.MachineStatus;

/** Vue réduite d'une machine, visible par tout utilisateur connecté pour choisir où lancer un job. */
public record AvailableMachine(String id, String name, MachineKind kind, MachineStatus status, int cpuCores,
                               long ramTotalMb, String gpuName, Long gpuMemoryTotalMb, Long gpuMemoryFreeMb,
                               boolean cuda) {

    static AvailableMachine of(MachineInfo m) {
        return new AvailableMachine(m.id(), m.name(), m.kind(), m.status(), m.cpuCores(), m.ramTotalMb(),
                m.gpuName(), m.gpuMemoryTotalMb(), m.gpuMemoryFreeMb(), m.cuda());
    }
}
