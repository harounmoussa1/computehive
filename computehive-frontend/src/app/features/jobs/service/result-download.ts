import { HttpResponse } from '@angular/common/http';

function safeName(name: string): string | undefined {
  const clean = name.split(/[\\/]/).pop()?.replace(/[\x00-\x1f\x7f]/g, '').trim();
  return clean && clean !== '.' && clean !== '..' ? clean : undefined;
}

export function downloadJobResult(response: HttpResponse<Blob>, originalName?: string | null): void {
  if (!response.body) throw new Error('Résultat vide');
  const disposition = response.headers.get('Content-Disposition') ?? '';
  const encoded = /filename\*\s*=\s*UTF-8'[^']*'([^;]+)/i.exec(disposition);
  let headerName: string | undefined;
  if (encoded) {
    try { headerName = safeName(decodeURIComponent(encoded[1].trim().replace(/^"|"$/g, ''))); }
    catch { /* Try the ordinary filename below. */ }
  }
  if (!headerName) {
    const match = /filename\s*=\s*(?:"([^"]+)"|([^;]+))/i.exec(disposition);
    if (match) headerName = safeName(match[1] ?? match[2]);
  }
  const name = safeName(originalName ?? '') ?? headerName;
  if (!name) throw new Error('Nom original du résultat indisponible');
  const url = URL.createObjectURL(response.body);
  const link = document.createElement('a');
  link.href = url;
  link.download = name;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
