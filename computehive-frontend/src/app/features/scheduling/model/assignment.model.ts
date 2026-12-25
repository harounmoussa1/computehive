export interface Assignment {
  id: string; job: { id: string; name: string; type: string }; machine: { id: string; name: string; type: string };
  attemptId: number; status: string; resumeFrom?: { epoch?: number } | null; runningSince?: string | null;
  createdAt: string; endedAt?: string | null; endReason?: string | null; logTail?: string | null;
}
