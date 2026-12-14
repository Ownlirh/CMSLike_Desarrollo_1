package cibertec.pe.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@ControllerAdvice
public class ErroresController {

    private boolean esApi(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && uri.startsWith(request.getContextPath() + "/admin/api/");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Object mostrarDatosInvalidos(IllegalArgumentException error, HttpServletRequest request,
                                        HttpServletResponse response, Model modelo) {
        String mensaje = error.getMessage() != null ? error.getMessage() : "Los datos enviados no son válidos.";
        if (esApi(request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", mensaje));
        }
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        modelo.addAttribute("tituloError", "Revisa los datos ingresados");
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object mostrarAccesoDenegado(AccessDeniedException error, HttpServletRequest request,
                                        HttpServletResponse response, Model modelo) {
        String mensaje = error.getMessage() != null ? error.getMessage() : "No tienes permisos para realizar esta acción.";
        if (esApi(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", mensaje));
        }
        response.setStatus(HttpStatus.FORBIDDEN.value());
        modelo.addAttribute("tituloError", "Acceso no permitido");
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Object mostrarConflictoDatos(DataIntegrityViolationException error, HttpServletRequest request,
                                        HttpServletResponse response, Model modelo) {
        String mensaje = "Ya existe un registro con ese identificador o ruta.";
        if (esApi(request)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", mensaje));
        }
        response.setStatus(HttpStatus.CONFLICT.value());
        modelo.addAttribute("tituloError", "Conflicto con los datos existentes");
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Object mostrarEstadoHttp(ResponseStatusException error, HttpServletRequest request,
                                    HttpServletResponse respuesta, Model modelo) {
        int codigo = error.getStatusCode().value();
        HttpStatus estado = HttpStatus.resolve(codigo);
        String detalle = error.getReason();
        if (detalle == null || detalle.isBlank()) {
            detalle = estado == HttpStatus.NOT_FOUND
                    ? "El recurso solicitado no existe o ya no está disponible."
                    : "No se pudo completar la operación solicitada.";
        }
        if (esApi(request)) {
            return ResponseEntity.status(codigo).body(Map.of("error", detalle));
        }
        respuesta.setStatus(codigo);
        modelo.addAttribute("tituloError", estado != null ? estado.getReasonPhrase() : "Aviso del sistema");
        modelo.addAttribute("mensaje", detalle);
        return "error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object mostrarRecursoNoEncontrado(NoResourceFoundException error, HttpServletRequest request,
                                             HttpServletResponse response, Model modelo) {
        String mensaje = "El recurso solicitado no está disponible.";
        if (esApi(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", mensaje));
        }
        response.setStatus(HttpStatus.NOT_FOUND.value());
        modelo.addAttribute("tituloError", "Página no encontrada");
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public Object mostrarErrorGeneral(Exception error, HttpServletRequest request,
                                      HttpServletResponse response, Model modelo) {
        String mensaje = "No se pudo procesar tu solicitud en este momento.";
        if (esApi(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", mensaje));
        }
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        modelo.addAttribute("tituloError", "Ocurrió un inconveniente");
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }
}