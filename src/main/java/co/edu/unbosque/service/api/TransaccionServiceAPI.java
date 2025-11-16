package co.edu.unbosque.service.api;

import co.edu.unbosque.entity.Transaccion;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

/**
 * Interfaz que expone operaciones de negocio para Transaccion.
 */
public interface TransaccionServiceAPI {

    // — MÉTODOS HEREDADOS DE GenericServiceAPI<Transaccion, Long> — //
    List<Transaccion> getAll();
    Transaccion get(Long id);
    Transaccion save(Transaccion transaccion);
    void delete(Long id);
    boolean existsById(Long id);

    // — MÉTODOS PERSONALIZADOS QUE USA EL CONTROLADOR — //

    /**
     * Obtiene todas las transacciones asociadas a un usuario (por ID numérico).
     *
     * @param usuarioId identificador del usuario
     * @return lista de Transaccion
     */
    List<Transaccion> findByUsuarioId(Long usuarioId);

    /**
     * Obtiene todas las transacciones registradas bajo cierta identificación (para invitados).
     *
     * @param identificacion cadena que identifica al invitado
     * @return lista de Transaccion
     */
    List<Transaccion> findByIdentificacion(String identificacion);
	ByteArrayInputStream generateTransactionReport() throws IOException;
}
