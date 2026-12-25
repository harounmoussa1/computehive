export function httpErrorMessage(error: any, fallback: string): string {
  if (error?.status === 0) return 'Backend inaccessible. Vérifiez Docker, le port 8080 et le proxy Angular.';
  return error?.error?.detail || error?.error?.error || error?.error?.message || error?.message || fallback;
}
