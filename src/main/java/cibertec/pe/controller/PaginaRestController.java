package cibertec.pe.controller;

import cibertec.pe.model.Usuario;
import cibertec.pe.service.IPaginaService;
import cibertec.pe.service.IUsuarioService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/admin/api/paginas")
public class PaginaRestController {

    private final IPaginaService paginas;
    private final IUsuarioService usuarios;

    public PaginaRestController(
            IPaginaService paginas,
            IUsuarioService usuarios) {

        this.paginas = paginas;
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<PaginaDto> listarPaginas(
            Principal principal,
            @RequestParam(required = false) String buscar) {

        Usuario actor =
                usuarios.buscarUsuario(principal.getName());

        return paginas.listarPaginas(actor, buscar)
                .stream()
                .map(pagina -> new PaginaDto(
                        pagina.getId(),
                        pagina.getRuta(),
                        paginas.obtenerTituloReferencia(pagina),
                        pagina.getPublicadaId(),
                        pagina.isArchivada()
                ))
                .toList();
    }

    public record PaginaDto(
            Long id,
            String ruta,
            String titulo,
            Long publicadaId,
            boolean archivada
    ) {
    }
}