export const PANEL = '/admin/DashBoardAdminCMSPanel';

export interface Sesion {
  nombre: string;
  rol: string;
  puedeCrear: boolean;
  puedeRevisar: boolean;
  esManager: boolean;
  cabeceraCsrf: string;
  parametroCsrf: string;
  tokenCsrf: string;
}
