package co.edu.unbosque.repository;

import co.edu.unbosque.entity.Transaccion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    // Filtra directamente por el campo usuario_id (clave foránea numérica)
    List<Transaccion> findByUsuario_Id(Long usuarioId);

    // (Se puede mantener también para invitados, si antes guardabas "identificacion" en sesión)
    List<Transaccion> findByIdentificacion(String identificacion);
}
