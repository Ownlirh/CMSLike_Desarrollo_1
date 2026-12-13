import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Pagina } from '../models/pagina';
import { Sesion } from '../models/sesion';

@Injectable({ providedIn: 'root' })
export class PaginaService {
  private readonly http = inject(HttpClient);
  private readonly api = '/admin/api';

  obtenerSesion() {
    return this.http.get<Sesion>(this.api + '/sesion');
  }

  listar(buscar: string) {
    return this.http.get<Pagina[]>(this.api + '/paginas', { params: { buscar } });
  }

  cambiarArchivo(pagina: Pagina, sesion: Sesion) {
    return this.http.put<void>(this.api + '/paginas/' + pagina.id + '/archivo',
      { archivada: !pagina.archivada },
      { headers: { [sesion.cabeceraCsrf]: sesion.tokenCsrf } });
  }
}
