export interface Usage {
  user: { id: string; name?: string | null; type?: string | null };
  gpuSeconds: number; cpuSeconds: number; jobsCompleted: number; lastJobAt?: string | null; priority: number;
}
