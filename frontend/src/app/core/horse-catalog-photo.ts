/**
 * Fotos locales en /ejemplares/{nombre}.jpg (mismo nombre que el ejemplar en la API).
 */
export function horseCatalogPhotoUrl(horseName: string): string {
  if (!horseName) return '';
  return `/ejemplares/${encodeURIComponent(horseName)}.jpg`;
}
