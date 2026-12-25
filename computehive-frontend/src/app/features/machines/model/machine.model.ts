export type MachineStatus = 'ONLINE' | 'BUSY' | 'DEAD';
export interface Machine {
  id: string; agentId?: string; name: string; kind: 'GPU' | 'CPU'; status: MachineStatus; agentVersion?: string;
  cpuCores: number; ramTotalMb: number; gpuName?: string | null; gpuMemoryTotalMb?: number | null;
  gpuMemoryFreeMb?: number | null; gpuUtilizationPercent?: number | null; cuda: boolean;
  registeredAt?: string; lastHeartbeat?: string;
}
