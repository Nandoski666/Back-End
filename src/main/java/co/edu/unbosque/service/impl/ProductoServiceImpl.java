package co.edu.unbosque.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unbosque.entity.Producto;
import co.edu.unbosque.repository.ProductoRepository;
import co.edu.unbosque.service.api.ProductoServiceAPI;
import co.edu.unbosque.utils.GenericServiceImpl;

@Service
public class ProductoServiceImpl extends GenericServiceImpl<Producto, Long> implements ProductoServiceAPI {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public CrudRepository<Producto, Long> getDao() {
        return productoRepository;
    }
	@Override
	public Producto update(Producto producto) {
	    Producto existingProducto = productoRepository.findById(producto.getId()).orElse(null);
	    if (existingProducto == null) {
	        return null; // o lanzar excepción según tu diseño
	    }

	    // Actualizar campos
	    existingProducto.setReferencia(producto.getReferencia());
	    existingProducto.setDescripcion(producto.getDescripcion());
	    existingProducto.setPrecioVentaActual(producto.getPrecioVentaActual());

	    return productoRepository.save(existingProducto);
	}



    /**
     * Descuenta la cantidad solicitada de un producto si existe stock suficiente.
     *
     * @param idProducto ID del producto a actualizar.
     * @param cantidad   Cantidad a descontar.
     * @return El producto actualizado.
     * @throws NoSuchElementException   Si no se encuentra ningún producto con ese ID.
     * @throws IllegalArgumentException Si la cantidad es inválida o no hay stock suficiente.
     */
    @Transactional
    public Producto descontarExistencias(Long idProducto, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que cero.");
        }

        Optional<Producto> opcionalProducto = productoRepository.findById(idProducto);
        Producto existente = opcionalProducto
            .orElseThrow(() -> new NoSuchElementException(
                "Producto con ID " + idProducto + " no encontrado."
            ));

        int stockActual = existente.getExistencia();
        if (stockActual < cantidad) {
            throw new IllegalArgumentException(
                "No hay stock suficiente para el producto (ID " + idProducto + "). " +
                "Stock actual: " + stockActual + ", cantidad solicitada: " + cantidad + "."
            );
        }

        existente.setExistencia(stockActual - cantidad);
        return productoRepository.save(existente);
    }

    @Override
    public List<Producto> getAllByIds(List<Long> ids) {
        List<Producto> productos = new ArrayList<>();
        productoRepository.findAllById(ids).forEach(productos::add);
        return productos;
    }
}
