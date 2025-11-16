package co.edu.unbosque.service.api;

import co.edu.unbosque.entity.DetalleVenta;
import co.edu.unbosque.utils.GenericServiceAPI;
import java.util.List;

public interface DetalleVentaServiceAPI extends GenericServiceAPI<DetalleVenta, Long> {
    List<DetalleVenta> findByTransaccionId(Long idTransaccion);
}
