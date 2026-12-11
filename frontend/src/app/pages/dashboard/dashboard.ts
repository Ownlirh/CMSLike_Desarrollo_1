import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Navbar } from '../../components/navbar/navbar';
import { Pagina } from '../../models/pagina';
import { PaginaService } from '../../services/pagina.service';

@Component({
  selector: 'app-dashboard',
  imports: [Navbar, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  private paginaService = inject(PaginaService);

  paginas = signal<Pagina[]>([]);
  cargando = signal(false);
  error = signal('');

  buscar = '';

  ngOnInit(): void {
    this.cargarPaginas();
  }

  cargarPaginas(): void {
    this.cargando.set(true);
    this.error.set('');

    this.paginaService.listar(this.buscar).subscribe({
      next: (datos) => {
        this.paginas.set(datos);
        this.cargando.set(false);
      },
      error: (error) => {
        console.error(error);
        this.error.set('No se pudieron cargar las páginas. Comprueba el servidor y la sesión.');
        this.cargando.set(false);
      }
    });
  }

  limpiar(): void {
    this.buscar = '';
    this.cargarPaginas();
  }
}
