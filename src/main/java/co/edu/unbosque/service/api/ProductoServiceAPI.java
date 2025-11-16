package co.edu.unbosque.service.api;

import java.util.List;

import co.edu.unbosque.utils.GenericServiceAPI;
import co.edu.unbosque.entity.Producto;

public interface ProductoServiceAPI extends GenericServiceAPI<Producto, Long> {

    /**
     * Descuenta una cantidad del stock de un producto si hay existencia suficiente.
     *
     * @param idProducto ID del producto a actualizar.
     * @param cantidad   Cantidad a descontar.
     * @return El producto actualizado con la nueva existencia.
     */
    Producto descontarExistencias(Long idProducto, Integer cantidad);

    /**
     * Devuelve todos los productos cuyos IDs estén en la lista proporcionada.
     *
     * @param ids Lista de IDs de productos.
     * @return Lista de productos encontrados.
     */
    List<Producto> getAllByIds(List<Long> ids);
    Producto update(Producto producto);
}
