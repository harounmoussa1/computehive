package tn.eniso.computehive.modules.dashboard.infra;

import tn.eniso.computehive.core.infra.util.Checks;
import tn.eniso.computehive.modules.jobs.infra.JobInfo;
import tn.eniso.computehive.modules.jobs.infra.JobStatus;
import tn.eniso.computehive.modules.jobs.infra.JobType;
import tn.eniso.computehive.modules.quotas.infra.UsageInfo;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Données strictement personnelles du tableau de bord d'un membre. */
public record MemberDashboardSnapshot(
        Instant generatedAt,
        Map<JobStatus, Integer> jobsByStatus,
        List<JobInfo> jobs,
        int hiddenFinishedJobs,
        UsageInfo usage,
        List<JobType> jobTypes) {

    public MemberDashboardSnapshot {
        Checks.requireNonNull(generatedAt, "generatedAt");
        Checks.requireNonNull(usage, "usage");
        jobsByStatus = Collections.unmodifiableMap(new EnumMap<>(jobsByStatus));
        jobs = List.copyOf(jobs);
        jobTypes = List.copyOf(jobTypes);
        Checks.require(hiddenFinishedJobs >= 0, "hiddenFinishedJobs must not be negative");
    }
}
