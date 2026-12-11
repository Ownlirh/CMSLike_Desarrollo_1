package cibertec.pe.controller;

import cibertec.pe.model.Rol;
import cibertec.pe.model.Usuario;
import cibertec.pe.service.IPaginaService;
import cibertec.pe.service.IPermisoService;
import cibertec.pe.service.IUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/admin/api")
public class PaginaRestController {
    private final IPaginaService paginas;
    private final IPermisoService permisos;
    private final IUsuarioService usuarios;

    public PaginaRestController(IPaginaService paginas, IPermisoService permisos, IUsuarioService usuarios) {
        this.paginas = paginas;
        this.permisos = permisos;
        this.usuarios = usuarios;
    }

    @GetMapping("/sesion")
    public SesionDto obtenerSesion(Principal principal, CsrfToken csrf) {
        Usuario actor = usuarios.buscarUsuario(principal.getName());
        return new SesionDto(actor.getNombre(), actor.getRol().getEtiqueta(), permisos.puedeCrear(actor),
                actor.getRol().puedeRevisar(), actor.getRol() == Rol.MANAGER,
                csrf.getHeaderName(), csrf.getParameterName(), csrf.getToken());
    }

    @GetMapping("/paginas")
    public List<PaginaDto> listarPaginas(Principal principal, @RequestParam(required = false) String buscar) {
        Usuario actor = usuarios.buscarUsuario(principal.getName());
        return paginas.listarPaginas(actor, buscar).stream()
                .map(pagina -> new PaginaDto(pagina.getId(), pagina.getRuta(), paginas.obtenerTituloReferencia(pagina),
                        pagina.getPublicadaId(), pagina.isArchivada()))
                .toList();
    }

    @PutMapping("/paginas/{id}/archivo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarArchivo(Principal principal, @PathVariable Long id, @RequestBody ArchivoDto cambio) {
        Usuario actor = usuarios.buscarUsuario(principal.getName());
        if (cambio.archivada() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica si la página debe quedar archivada.");
        }
        if (cambio.archivada()) {
            paginas.archivarPagina(actor, id);
        } else {
            paginas.desarchivarPagina(actor, id);
        }
    }

    public record SesionDto(String nombre, String rol, boolean puedeCrear, boolean puedeRevisar,
                            boolean esManager, String cabeceraCsrf, String parametroCsrf, String tokenCsrf) {
    }

    public record PaginaDto(Long id, String ruta, String titulo, Long publicadaId, boolean archivada) {
    }

    public record ArchivoDto(Boolean archivada) {
    }
}
