import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { Sesion } from './models/sesion';

const sesion: Sesion = {
  nombre: 'manager', rol: 'Manager', puedeCrear: true, puedeRevisar: true, esManager: true,
  cabeceraCsrf: 'X-CSRF-TOKEN', parametroCsrf: '_csrf', tokenCsrf: 'token-de-prueba',
};

describe('Panel del CMS', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carga el listado y archiva usando la sesión y el token CSRF', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne('/admin/api/sesion').flush(sesion);
    const pagina = {id: 1, ruta: '/cusco', titulo: 'Cusco', publicadaId: 1, archivada: false};
    http.expectOne('/admin/api/paginas?buscar=').flush([pagina]);
    await fixture.whenStable();
    fixture.detectChanges();
    const vista = fixture.nativeElement as HTMLElement;
    expect(vista.querySelector('tbody')?.textContent).toContain('/cusco');
    expect(vista.querySelector('a[href$="/paginas/nueva"]')).not.toBeNull();
    const archivar = Array.from(vista.querySelectorAll('button')).find(b => b.textContent?.trim() === 'Archivar');
    expect(archivar).toBeDefined();
    archivar?.click();

    const solicitud = http.expectOne('/admin/api/paginas/1/archivo');
    expect(solicitud.request.method).toBe('PUT');
    expect(solicitud.request.headers.get('X-CSRF-TOKEN')).toBe(sesion.tokenCsrf);
    expect(solicitud.request.body).toEqual({archivada: true});
    solicitud.flush(null, {status: 204, statusText: 'No Content'});
    http.expectOne('/admin/api/paginas?buscar=').flush([{...pagina, archivada: true}]);
    fixture.detectChanges();
    expect(vista.querySelector('tbody')?.textContent).toContain('Archivada');
    expect(vista.querySelector('tbody a')).toBeNull();
  });

  it('ofrece volver al login después de un 401', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne('/admin/api/sesion').flush(null, {status: 401, statusText: 'Unauthorized'});
    fixture.detectChanges();
    const vista = fixture.nativeElement as HTMLElement;
    expect(vista.querySelector('[role="alert"] a')?.getAttribute('href')).toBe('/admin/ingresar');
    expect(vista.querySelector('tbody')).toBeNull();
  });
});
