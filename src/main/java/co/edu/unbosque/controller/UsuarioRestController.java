package co.edu.unbosque.controller;

import co.edu.unbosque.entity.Usuario;
import co.edu.unbosque.service.api.UsuarioServiceAPI;
import co.edu.unbosque.utils.Mail;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuario")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class UsuarioRestController {

    @Autowired
    private UsuarioServiceAPI usuarioServiceAPI;

    @GetMapping("/all")
    public ResponseEntity<List<Usuario>> getAll() {
        List<Usuario> usuarios = usuarioServiceAPI.getAll();
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping("/register")
    public ResponseEntity<Usuario> register(@RequestBody Usuario usuario) {
        String contrasenaTemporal = generarContrasenaTemporal(10);
        new Mail().enviarContrasenaTemporal(
                usuario.getCorreoUsuario(),
                "Your temporary password",
                contrasenaTemporal
        );
        usuario.setClaveUsrio(contrasenaTemporal);
        Usuario creado = usuarioServiceAPI.register(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario credentials, HttpServletRequest request) {
        Usuario usuarioValidado = usuarioServiceAPI.validateCredentials(
                credentials.getCorreoUsuario(),
                credentials.getClaveUsrio()
        );

        if (usuarioValidado == null) {
            Usuario usuarioExistente = usuarioServiceAPI.findByCorreoUsuario(credentials.getCorreoUsuario());
            if (usuarioExistente != null) {
                if (usuarioExistente.getIntentos() >= 3 || usuarioExistente.getEstado() == 1) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("success", false, "message", "Usuario bloqueado por exceso de intentos fallidos"));
                }

                int intentosNuevos = usuarioExistente.getIntentos() + 1;
                usuarioExistente.setIntentos(intentosNuevos);
                if (intentosNuevos >= 3) usuarioExistente.setEstado((byte) 1);
                usuarioServiceAPI.update(usuarioExistente);

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Credenciales incorrectas"));
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Usuario no encontrado"));
        }

        if (usuarioValidado.getEstado() == 1) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Usuario bloqueado. Contacte al administrador."));
        }

        usuarioValidado.setIntentos(0);
        usuarioServiceAPI.update(usuarioValidado);

        // Regenerar sesión (previniendo fixation)
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute("usuario", usuarioValidado);
        newSession.setMaxInactiveInterval(30 * 60);

        Map<String, Object> usuarioSeguro = Map.of(
                "id", usuarioValidado.getId(),
                "correoUsuario", usuarioValidado.getCorreoUsuario(),
                "idTipoUsuario", usuarioValidado.getIdTipoUsuario(),
                "estado", usuarioValidado.getEstado()
        );

        return ResponseEntity.ok(Map.of("success", true, "message", "Login exitoso", "usuario", usuarioSeguro));
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Sesión cerrada correctamente"));
    }

    // OBTENER PERFIL
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        Usuario usuario = usuarioServiceAPI.get(id);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Usuario no encontrado"));
        }
        Map<String, Object> usuarioSeguro = Map.of(
                "id", usuario.getId(),
                "correoUsuario", usuario.getCorreoUsuario(),
                "idTipoUsuario", usuario.getIdTipoUsuario(),
                "estado", usuario.getEstado()
        );
        return ResponseEntity.ok(Map.of("success", true, "usuario", usuarioSeguro));
    }

    /**
     * ÚNICO endpoint PUT("/{id}") — fusiona la funcionalidad de actualización de perfil
     * y refresco de sesión. Evita duplicados de mapeo.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUsuario(@PathVariable Long id,
                                           @RequestBody Usuario datosActualizados,
                                           HttpServletRequest request) {
        Usuario existente = usuarioServiceAPI.get(id);
        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Usuario no encontrado"));
        }

     /**   // Actualizar los campos permitidos
        if (datosActualizados.getLoginUsrio() != null) existente.setLoginUsrio(datosActualizados.getLoginUsrio());
        if (datosActualizados.getCorreoUsuario() != null) existente.setCorreoUsuario(datosActualizados.getCorreoUsuario());
        if (datosActualizados.getIdTipoUsuario() != null) existente.setIdTipoUsuario(datosActualizados.getIdTipoUsuario());
        if (datosActualizados.getEstado() != null) existente.setEstado(datosActualizados.getEstado());
        if (datosActualizados.getIntentos() != null) existente.setIntentos(datosActualizados.getIntentos());
**/
        Usuario actualizado = usuarioServiceAPI.update(existente);

        // Refrescar sesión si existe
        HttpSession session = request.getSession(false);
        if (session != null) session.setAttribute("usuario", actualizado);

        Map<String, Object> usuarioSeguro = Map.of(
                "id", actualizado.getId(),
                "correoUsuario", actualizado.getCorreoUsuario(),
                "idTipoUsuario", actualizado.getIdTipoUsuario(),
                "estado", actualizado.getEstado()
        );

        return ResponseEntity.ok(Map.of("success", true, "message", "Perfil actualizado correctamente", "usuario", usuarioSeguro));
    }

    // CAMBIAR CONTRASEÑA
    @PutMapping("/{id}/password")
    public ResponseEntity<?> cambiarContrasena(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {

        String currentPassword = body.get("currentPassword");
        String newPassword = body.get("newPassword");

        Usuario usuario = usuarioServiceAPI.get(id);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Usuario no encontrado"));
        }

        boolean valid = usuarioServiceAPI.validateCredentials(usuario.getCorreoUsuario(), currentPassword) != null;
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "La contraseña actual es incorrecta"));
        }

        usuarioServiceAPI.changePassword(id, newPassword);

        HttpSession session = request.getSession(false);
        if (session != null) {
            Usuario actualizado = usuarioServiceAPI.get(id);
            session.setAttribute("usuario", actualizado);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Contraseña actualizada correctamente"));
    }

    @GetMapping("/current")
    public ResponseEntity<Usuario> obtenerUsuarioActual(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario != null) {
            return ResponseEntity.ok(usuario);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Usuario usuario = usuarioServiceAPI.get(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        usuarioServiceAPI.delete(id);
        return ResponseEntity.noContent().build();
    }

    private String generarContrasenaTemporal(int longitud) {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder contrasena = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            int pos = (int) (Math.random() * caracteres.length());
            contrasena.append(caracteres.charAt(pos));
        }
        return contrasena.toString();
    }

    @PostMapping("/recuperar-contrasena")
    public ResponseEntity<String> recuperarContrasena(@RequestParam String correo) {
        Usuario usuario = usuarioServiceAPI.findByCorreoUsuario(correo);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Correo no encontrado.");
        }

        // Generar nueva contraseña temporal
        String nuevaContrasena = generarContrasenaTemporal(10);

        // Enviar correo con la nueva contraseña
        String nombre = usuario.getLoginUsrio() != null ? usuario.getLoginUsrio() : "Usuario";
        new Mail().enviarCorreoRecuperacion(correo, nombre, nuevaContrasena);

        // Actualizar contraseña (changePassword hace hash y guarda)
        usuarioServiceAPI.changePassword(usuario.getId(), nuevaContrasena);

        return ResponseEntity.ok("Contraseña temporal enviada al correo.");
    }
}
