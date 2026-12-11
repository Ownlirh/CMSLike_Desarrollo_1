import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Pagina } from '../models/pagina';

@Injectable({
  providedIn: 'root'
})
export class PaginaService {

  private http = inject(HttpClient);

  private apiUrl = '/admin/api/paginas';

  listar(buscar: string = ''): Observable<Pagina[]> {
    return this.http.get<Pagina[]>(this.apiUrl, {
      params: { buscar }
    });
  }
}
