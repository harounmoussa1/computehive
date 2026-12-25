export type DiagnosisStatus = 'PENDING' | 'RUNNING' | 'DONE' | 'UNAVAILABLE';
export interface Diagnosis {
  jobId: string; attemptId: number; status: DiagnosisStatus;
  category: 'OUT_OF_MEMORY' | 'MISSING_DEPENDENCY' | 'DATA' | 'CODE_BUG' | 'CONFIGURATION' | 'ENVIRONMENT' | 'UNKNOWN';
  cause?: string | null; suggestion?: string | null; model?: string | null; createdAt: string; updatedAt: string;
}
