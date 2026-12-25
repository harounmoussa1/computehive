/** Accepts either a plain JSON array or common Spring pagination envelopes. */
export function readApiCollection<T>(payload: unknown): T[] {
  if (Array.isArray(payload)) return payload as T[];
  if (payload && typeof payload === 'object') {
    const value = payload as Record<string, unknown>;
    if (Array.isArray(value['content'])) return value['content'] as T[];
    if (Array.isArray(value['items'])) return value['items'] as T[];
    if (Array.isArray(value['data'])) return value['data'] as T[];
  }
  return [];
}
