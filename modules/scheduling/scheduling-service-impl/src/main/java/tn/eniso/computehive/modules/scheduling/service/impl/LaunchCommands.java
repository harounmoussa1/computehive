package tn.eniso.computehive.modules.scheduling.service.impl;

import java.time.Duration;
import java.util.Optional;
import tn.eniso.computehive.modules.machines.infra.MachineInfo;
import java.util.List;
import tn.eniso.computehive.modules.jobs.infra.JobInfo;
import tn.eniso.computehive.modules.scheduling.infra.Assignment;
import tn.eniso.computehive.modules.scheduling.infra.ResumePoint;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentCommand;

/** Construction de l'ordre {@code LaunchJob} d'une tentative : le même à chaque (re)envoi, avec le même {@code command_id}. */
final class LaunchCommands {

    private LaunchCommands() {
    }

    /**
     * @param machine          machine de la tentative ; vide si elle n'est plus connue
     * @param defaultMaxRuntime durée maximale appliquée à un job qui n'en demande pas ; zéro = pas de limite
     */
    static AgentCommand.LaunchJob of(Assignment assignment, JobInfo job, Optional<MachineInfo> machine,
                                     Duration defaultMaxRuntime) {
        ResumePoint resume = assignment.getResumeFrom();
        // En v1, une machine n'utilise qu'un GPU : celui annoncé en premier par son agent.
        List<Integer> gpuIndices = job.requirements().gpu()
                ? machine.map(MachineInfo::gpuIndex).map(List::of).orElse(List.of())
                : List.of();
        long maxRuntime = job.requirements().maxRuntimeSeconds() > 0
                ? job.requirements().maxRuntimeSeconds()
                : defaultMaxRuntime.toSeconds();
        return new AgentCommand.LaunchJob(assignment.getLaunchCommandId(), job.id(), assignment.getAttemptId(),
                job.type().name(), job.params().epochs(), job.params().learningRate(), job.params().batchSize(),
                resume.epoch(), resume.checkpointKey(), resume.checkpointSha256(),
                job.bundle() == null ? null : job.bundle().entrypoint(),
                job.bundle() == null ? null : job.bundle().config(),
                job.bundle() == null ? List.of() : job.bundle().files().stream()
                        .map(file -> new AgentCommand.LaunchFile(file.key(), file.sha256(), file.sizeBytes(),
                                file.kind(), file.name()))
                        .toList(),
                gpuIndices, maxRuntime);
    }

    /** Point de reprise d'un job : son checkpoint officiel, ou zéro s'il n'en a pas. */
    static ResumePoint resumePointOf(JobInfo job) {
        return job.lastCheckpoint() == null
                ? ResumePoint.FROM_SCRATCH
                : new ResumePoint(job.lastCheckpoint().epoch(), job.lastCheckpoint().storageKey(),
                job.lastCheckpoint().sha256());
    }
}
