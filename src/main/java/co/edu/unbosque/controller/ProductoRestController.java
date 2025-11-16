package co.edu.unbosque.controller;

import java.util.List;

import co.edu.unbosque.entity.Producto;
import co.edu.unbosque.service.api.ProductoServiceAPI;
import co.edu.unbosque.utils.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RestController
@RequestMapping("/producto")
public class ProductoRestController {

    @Autowired
    private ProductoServiceAPI productoServiceAPI;

    /**
     * Devuelve todos los productos.
     */
    @GetMapping("/getAll")
    public ResponseEntity<List<Producto>> getAll() {
        List<Producto> productos = productoServiceAPI.getAll();
        return ResponseEntity.ok(productos);
    }

    /**
     * Crea o actualiza un producto.
     */
    @PostMapping("/saveProducto")
    public ResponseEntity<Producto> save(@RequestBody Producto producto) {
        Producto obj = productoServiceAPI.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(obj);
    }

    /**
     * Obtiene un producto por su ID.
     * Lanza ResourceNotFoundException si no existe.
     */
    @GetMapping("/findRecord/{id}")
    public ResponseEntity<Producto> getProductoById(@PathVariable Long id) throws ResourceNotFoundException {
        Producto producto = productoServiceAPI.get(id);
        if (producto == null) {
            throw new ResourceNotFoundException("Record not found for <Producto> " + id);
        }
        return ResponseEntity.ok(producto);
    }

    /**
     * Devuelve todos los productos cuyos IDs están en la lista proporcionada.
     * Útil para conocer el stock de múltiples productos en un solo llamado.
     */
    @PostMapping("/stock")
    public ResponseEntity<List<Producto>> obtenerStockProductos(@RequestBody List<Long> ids) {
        List<Producto> productos = productoServiceAPI.getAllByIds(ids);
        return ResponseEntity.ok(productos);
    }

    /**
     * Elimina un producto por su ID.
     * Lanza ResourceNotFoundException si no existe.
     * Retorna HTTP 204 (No Content) en caso de éxito.
     */
    @DeleteMapping("/deleteProducto/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws ResourceNotFoundException {
        Producto producto = productoServiceAPI.get(id);
        if (producto == null) {
            throw new ResourceNotFoundException("Record not found for <Producto> " + id);
        }
        productoServiceAPI.delete(id);
        return ResponseEntity.noContent().build();
    }
    /**
     * Actualiza un producto existente.
     * Lanza ResourceNotFoundException si no se encuentra el producto con el ID especificado.
     */
    @PutMapping(value = "/update")
    public ResponseEntity<Producto> update(@RequestBody Producto producto) {
        Producto existingProducto = productoServiceAPI.get(producto.getId());
        if (existingProducto == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Producto updatedProducto = productoServiceAPI.update(producto);
        return new ResponseEntity<>(updatedProducto, HttpStatus.OK);
    }

}
