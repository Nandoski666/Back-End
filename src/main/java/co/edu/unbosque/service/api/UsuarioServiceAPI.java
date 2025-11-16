package co.edu.unbosque.service.api;

import co.edu.unbosque.entity.Usuario;
import co.edu.unbosque.utils.GenericServiceAPI;

/**
 * Interfaz que expone operaciones de negocio para Usuario.
 */
public interface UsuarioServiceAPI extends GenericServiceAPI<Usuario, Long> {

    /**
     * Valida credenciales de inicio de sesión.
     *
     * @param correoUsuario correo del usuario
     * @param claveUsrio    contraseña del usuario
     * @return el Usuario si las credenciales son válidas, o null en caso contrario
     */
    Usuario validateCredentials(String correoUsuario, String claveUsrio);

    /**
     * Registra un nuevo usuario (con lógica adicional, por ejemplo envío de correo).
     *
     * @param modeloUsuario objeto Usuario a registrar
     * @return el Usuario registrado
     */
    Usuario register(Usuario modeloUsuario);

    /**
     * Actualiza los datos de un usuario existente.
     *
     * @param usuario objeto Usuario con los cambios ya aplicados
     * @return el Usuario actualizado
     */
    Usuario update(Usuario usuario);

    /**
     * Cambia la contraseña de un usuario.
     *
     * @param id               identificador del usuario
     * @param nuevaContrasena  nueva contraseña a establecer
     */
    void changePassword(Long id, String nuevaContrasena);
    Usuario findByCorreoUsuario(String correoUsuario);
    
    String hashSha1(String input);

    

}
