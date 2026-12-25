export type FileKind = 'CODE' | 'DATASET';
export interface StoredFile {
  id: string; owner: { id: string; name?: string | null; type?: string | null }; kind: FileKind; name: string;
  sha256: string; sizeBytes: number; entryCount: number; uncompressedBytes: number; entries: string[]; uploadedAt: string;
}
