export interface Pagina {
  id: number;
  ruta: string;
  titulo: string | null;
  publicadaId: number | null;
  archivada: boolean;
}
