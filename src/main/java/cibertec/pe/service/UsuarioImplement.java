package cibertec.pe.service;

import cibertec.pe.model.Rol;
import cibertec.pe.model.Usuario;
import cibertec.pe.repository.IConfiguracionRepository;
import cibertec.pe.repository.IUsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UsuarioImplement implements IUsuarioService {
    private final IUsuarioRepository usuarios;
    private final PasswordEncoder claves;
    private final IAuditoriaService auditoria;
    private final IConfiguracionRepository configuraciones;

    public UsuarioImplement(IUsuarioRepository usuarios, PasswordEncoder claves, IAuditoriaService auditoria,
                            IConfiguracionRepository configuraciones) {
        this.usuarios = usuarios;
        this.claves = claves;
        this.auditoria = auditoria;
        this.configuraciones = configuraciones;
    }

    @Override
    public Usuario buscarUsuario(String nombre) {
        return usuarios.findByNombre(nombre).filter(Usuario::isActivo)
                .orElseThrow(() -> new AccessDeniedException("Usuario sin acceso"));
    }

    @Override
    public void exigirManager(Usuario actor) {
        if (actor.getRol() != Rol.MANAGER) {
            throw new AccessDeniedException("Se requiere el rol Manager");
        }
    }

    @Override
    public List<Usuario> listarUsuarios(Usuario actor) {
        exigirManager(actor);
        return usuarios.findAll();
    }

    @Override
    public List<Usuario> listarCreadores(Usuario actor) {
        if (!actor.getRol().puedeRevisar()) {
            throw new AccessDeniedException("Se requiere un rol de revisión");
        }
        return usuarios.findByRolOrderByNombreAsc(Rol.CONTENT_CREATOR);
    }

    @Override
    @Transactional
    public Usuario registrarUsuario(Usuario actor, String nombre, String clave, Rol rol) {
        exigirManager(actor);
        Usuario nuevo = guardarUsuario(nombre, clave, rol);
        auditoria.registrar(actor, null, null, "REGISTRAR_USUARIO", nuevo.getNombre());
        return nuevo;
    }

    @Override
    @Transactional
    public Usuario registrarPublico(String nombre, String clave) {
        return guardarUsuario(nombre, clave, Rol.CONTENT_CREATOR);
    }

    @Override
    @Transactional
    public void actualizarUsuario(Usuario actor, Long id, Rol rol, boolean activo, String clave) {
        configuraciones.bloquearConfiguracion();
        exigirManager(buscarUsuario(actor.getNombre()));
        Usuario usuario = usuarios.bloquearUsuario(id)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un usuario."));
        if (id.equals(actor.getId()) && (rol != Rol.MANAGER || !activo)) {
            throw new IllegalArgumentException("Mantén tu cuenta activa con el rol Manager.");
        }
        if (!clave.isBlank() || usuario.isActivo() != activo || usuario.getRol() != rol) {
            usuario.setVersionSesion(usuario.getVersionSesion() + 1);
        }
        if (!clave.isBlank()) {
            validarClave(clave);
            usuario.setClave(claves.encode(clave));
        }
        usuario.setRol(rol);
        usuario.setActivo(activo);
        auditoria.registrar(actor, null, null, "ACTUALIZAR_USUARIO", usuario.getNombre());
    }

    @Override
    @Transactional
    public void eliminarUsuario(Usuario actor, Long id) {
        configuraciones.bloquearConfiguracion();
        Usuario gestor = buscarUsuario(actor.getNombre());
        exigirManager(gestor);

        Usuario objetivo = usuarios.bloquearUsuario(id)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un usuario."));

        if (objetivo.getId().equals(gestor.getId())) {
            throw new IllegalArgumentException("No puedes eliminar tu propia cuenta.");
        }

        if (objetivo.getRol() == Rol.MANAGER) {
            long totalManagers = usuarios.findAll().stream()
                    .filter(u -> u.getRol() == Rol.MANAGER)
                    .count();
            if (totalManagers <= 1) {
                throw new IllegalArgumentException("No puedes eliminar el último Manager del sistema.");
            }
        }

        String nombreEliminado = objetivo.getNombre();
        try {
            usuarios.delete(objetivo);
            usuarios.flush();
            auditoria.registrar(gestor, null, null, "ELIMINAR_USUARIO", nombreEliminado);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("No se puede eliminar el usuario porque tiene registros asociados.");
        }
    }

    @Override
    @Transactional
    public void iniciarManager(String nombre, String clave) {
        if (!nombre.isBlank() && !clave.isBlank() && usuarios.count() == 0) {
            guardarUsuario(nombre, clave, Rol.MANAGER);
        }
    }

    private Usuario guardarUsuario(String nombre, String clave, Rol rol) {
        if (!nombre.matches("[a-zA-Z0-9._-]{3,100}") || rol == null) {
            throw new IllegalArgumentException("Revisa el usuario, el rol y la longitud de la contraseña.");
        }
        validarClave(clave);
        if (usuarios.findByNombre(nombre).isPresent()) {
            throw new IllegalArgumentException("El usuario ya existe.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setClave(claves.encode(clave));
        usuario.setRol(rol);
        try {
            return usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("El usuario ya existe.");
        }
    }

    private void validarClave(String clave) {
        if (clave.length() < 12 || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Usa al menos 12 caracteres y hasta 72 bytes en la contraseña.");
        }
    }
}