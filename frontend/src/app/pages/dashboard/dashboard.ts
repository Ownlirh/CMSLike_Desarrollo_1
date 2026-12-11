import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { Navbar } from '../../components/navbar/navbar';
import { Pagina } from '../../models/pagina';
import { PANEL, Sesion } from '../../models/sesion';
import { PaginaService } from '../../services/pagina.service';

@Component({
  selector: 'app-dashboard',
  imports: [Navbar, FormsModule],
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly servicio = inject(PaginaService);
  private readonly destroyRef = inject(DestroyRef);
  private peticion?: Subscription;

  readonly panel = PANEL;
  readonly sesion = signal<Sesion | null>(null);
  readonly paginas = signal<Pagina[]>([]);
  readonly cargando = signal(true);
  readonly guardando = signal(false);
  readonly sesionExpirada = signal(false);
  readonly error = signal('');
  readonly mensaje = signal('');
  buscar = new URLSearchParams(window.location.search).get('buscar') ?? '';

  ngOnInit(): void {
    this.servicio.obtenerSesion().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (sesion) => {
        this.sesion.set(sesion);
        this.cargarPaginas();
      },
      error: (error: HttpErrorResponse) => this.mostrarError(error, 'No se pudo cargar la sesión.'),
    });
  }

  cargarPaginas(): void {
    this.peticion?.unsubscribe();
    this.cargando.set(true);
    this.error.set('');
    this.peticion = this.servicio.listar(this.buscar.trim()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (paginas) => {
        this.paginas.set(paginas);
        this.cargando.set(false);
      },
      error: (error: HttpErrorResponse) => this.mostrarError(error, 'No se pudieron cargar las páginas.'),
    });
  }

  limpiar(): void {
    this.buscar = '';
    this.cargarPaginas();
  }

  cambiarArchivo(pagina: Pagina): void {
    const sesion = this.sesion();
    if (!sesion?.puedeRevisar || this.guardando()) return;

    this.guardando.set(true);
    this.mensaje.set('');
    this.error.set('');
    this.servicio.cambiarArchivo(pagina, sesion).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.guardando.set(false);
        this.mensaje.set(pagina.archivada ? 'Página desarchivada.' : 'Página archivada.');
        this.cargarPaginas();
      },
      error: (error: HttpErrorResponse) => {
        this.guardando.set(false);
        this.mostrarError(error, 'No se pudo cambiar el estado de la página.');
      },
    });
  }

  private mostrarError(error: HttpErrorResponse, mensaje: string): void {
    this.cargando.set(false);
    if (error.status === 401) {
      this.sesion.set(null);
      this.paginas.set([]);
      this.sesionExpirada.set(true);
      this.error.set('Tu sesión ha terminado.');
      return;
    }
    this.error.set(mensaje);
  }
}
