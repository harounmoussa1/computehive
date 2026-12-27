export type JobStatus = 'PENDING' | 'RUNNING' | 'REASSIGNED' | 'DONE' | 'FAILED' | 'CANCELLED';
export type JobType = 'MNIST_TRAIN' | 'CUSTOM';
export interface JobParams { epochs: number; learningRate: number; batchSize: number; }
export interface JobRequirements { gpu: boolean; minGpuMemoryMb: number; machineId?: string | null; }
export interface Job {
  id: string; name: string; type: JobType; owner: { id: string; name?: string | null; type?: string | null };
  params: JobParams; requirements: JobRequirements; status: JobStatus;
  machine?: { id: string; name: string; type?: string } | null; currentEpoch: number; progress: number;
  lastLoss?: number | null; accuracy?: number | null; failureReason?: string | null;
  submittedAt: string; startedAt?: string | null; finishedAt?: string | null;
  result?: { key: string; sha256: string; sizeBytes: number; fileName?: string | null } | null;
}
export interface SubmitJobRequest {
  name: string; type: JobType; params: JobParams; requirements: JobRequirements;
  code?: { codeFileId: string; entrypoint: string; datasetFileIds: string[]; config?: string };
}
