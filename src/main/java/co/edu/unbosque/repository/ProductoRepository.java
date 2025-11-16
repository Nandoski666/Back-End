package co.edu.unbosque.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import co.edu.unbosque.entity.Producto;

@Repository
public interface ProductoRepository extends CrudRepository<Producto, Long> {
    
    /**
     * Devuelve todos los productos cuyos IDs estén en la lista proporcionada.
     *
     * @param ids Lista de IDs de productos.
     * @return Lista de productos encontrados.
     */
    List<Producto> findAllByIdIn(List<Long> ids);
}
