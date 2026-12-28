import { Job } from '../../jobs/model/job.model';
import { Machine } from '../../machines/model/machine.model';
import { Usage } from '../../quotas/model/quota.model';
export interface DashboardSnapshot {
  generatedAt: string; machinesByStatus: Record<string, number>; jobsByStatus: Record<string, number>;
  machines: Machine[]; jobs: Job[]; hiddenFinishedJobs: number; ranking: Usage[]; jobTypes: string[];
}
export interface MemberDashboardSnapshot {
  generatedAt: string; jobsByStatus: Record<string, number>; jobs: Job[]; hiddenFinishedJobs: number;
  usage: Usage; jobTypes: string[];
}
export interface Assignment {
  id: string; job: { id: string; name: string; type: string }; machine: { id: string; name: string; type: string };
  attemptId: number; status: string; resumeFrom?: { epoch?: number } | null;
  runningSince?: string | null; createdAt: string; endedAt?: string | null; endReason?: string | null; logTail?: string | null;
}
export interface JobDetails { job: Job; attempts: Assignment[]; attemptsAvailable: boolean; }

export interface UsageEvent { jobId: string; userId: string; userName: string | null; gpu: boolean; seconds: number; finishedAt: string; }
