package co.edu.unbosque.controller;

import co.edu.unbosque.entity.Transaccion;
import co.edu.unbosque.entity.DetalleVenta;
import co.edu.unbosque.entity.MetodoPago;
import co.edu.unbosque.entity.Usuario;
import co.edu.unbosque.entity.Venta;

import co.edu.unbosque.repository.ProductoRepository;
import co.edu.unbosque.service.api.TransaccionServiceAPI;
import co.edu.unbosque.service.api.DetalleVentaServiceAPI;
import co.edu.unbosque.service.api.MetodoPagoServiceAPI;
import co.edu.unbosque.service.api.ProductoServiceAPI;
import co.edu.unbosque.service.api.SalesReportServiceAPI;
import co.edu.unbosque.service.api.EmailServiceAPI;
import co.edu.unbosque.service.api.VentaServiceAPI;

import co.edu.unbosque.utils.Mail;
import co.edu.unbosque.utils.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Date;
import java.util.*;

/**
 * Controlador de transacciones con creación de VENTA antes de guardar TRANSACCION.
 * Mantiene los endpoints existentes y mejora /realizarCompra para persistir venta, transacción y detalles en una sola transacción.
 */
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RestController
@RequestMapping("/api/transacciones")
public class TransaccionRestController {

    private final ProductoRepository productoRepository;

    @Autowired
    private TransaccionServiceAPI transaccionServiceAPI;
    @Autowired
    private DetalleVentaServiceAPI detalleVentaServiceAPI;
    @Autowired
    private MetodoPagoServiceAPI metodoPagoServiceAPI;
    @Autowired
    private SalesReportServiceAPI salesReportServiceAPI;
    @Autowired
    private EmailServiceAPI emailServiceAPI;
    @Autowired
    private ProductoServiceAPI productoServiceAPI;
    @Autowired
    private VentaServiceAPI ventaServiceAPI; // <-- NUEVO: para guardar la venta primero

    TransaccionRestController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping("/usuario/{identificacion}")
    public List<Transaccion> findByUsuarioId(@PathVariable Long identificacion) {
        return transaccionServiceAPI.findByUsuarioId(identificacion);
    }

    @GetMapping("/download")
    public ResponseEntity<?> downloadTransactionReport() {
        try {
            List<Transaccion> transacciones = transaccionServiceAPI.getAll();
            if (transacciones.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "No hay transacciones para generar el reporte"));
            }
            ByteArrayInputStream in = salesReportServiceAPI.generateSalesReport();
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=reporte_ventas.xlsx");
            headers.add("Access-Control-Expose-Headers", "Content-Disposition");
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(new InputStreamResource(in));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al generar el reporte: " + e.getMessage()));
        }
    }

    @GetMapping(value = "/getAll")
    public ResponseEntity<?> getAll() {
        try {
            System.out.println("Recibida solicitud GET /api/transacciones/getAll");
            List<Transaccion> transacciones = transaccionServiceAPI.getAll();
            System.out.println("Transacciones encontradas: " + transacciones.size());
            return ResponseEntity.ok().body(Map.of("success", true, "transacciones", transacciones));
        } catch (Exception e) {
            System.err.println("Error al obtener las transacciones: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al obtener las transacciones: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/saveTransaccion")
    public ResponseEntity<Transaccion> save(@RequestBody Transaccion transaccion) {
        Transaccion obj = transaccionServiceAPI.save(transaccion);
        return new ResponseEntity<>(obj, HttpStatus.OK);
    }

    @GetMapping(value = "/findRecord/{id}")
    public ResponseEntity<Transaccion> getTransaccionById(@PathVariable Long id) throws ResourceNotFoundException {
        Transaccion transaccion = transaccionServiceAPI.get(id);
        if (transaccion == null) {
            new ResourceNotFoundException("Record not found for <Transaccion>" + id);
        }
        return ResponseEntity.ok().body(transaccion);
    }

    @DeleteMapping(value = "/deleteTransaccion/{id}")
    public ResponseEntity<Transaccion> delete(@PathVariable Long id) {
        Transaccion transaccion = transaccionServiceAPI.get(id);
        if (transaccion != null) {
            transaccionServiceAPI.delete(id);
        } else {
            return new ResponseEntity<>(transaccion, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(transaccion, HttpStatus.OK);
    }

    @GetMapping("/detalles/{transaccionId}")
    public ResponseEntity<?> obtenerDetallesTransaccion(@PathVariable Long transaccionId, HttpSession session) {
        Usuario usuarioActual = (Usuario) session.getAttribute("usuario");
        if (usuarioActual == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Usuario no autenticado"));
        }
        try {
            Transaccion transaccion = transaccionServiceAPI.get(transaccionId);
            if (transaccion == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Transacción no encontrada"));
            }
            if (!transaccion.getIdentificacion().equals(usuarioActual.getLoginUsrio())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "No tiene permiso para ver esta transacción"));
            }
            List<DetalleVenta> detalles = detalleVentaServiceAPI.findByTransaccionId(transaccionId);
            Map<String, Object> response = new HashMap<>();
            response.put("transaccion", Map.of(
                    "id", transaccion.getId(),
                    "fecha", transaccion.getFechaHora(),
                    "total", transaccion.getValorTx(),
                    "estado", transaccion.getEstado()
            ));
            response.put("detalles", detalles);
            response.put("usuario", Map.of(
                    "id", usuarioActual.getId(),
                    "nombre", usuarioActual.getLoginUsrio(),
                    "correo", usuarioActual.getCorreoUsuario()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al obtener los detalles: " + e.getMessage()));
        }
    }

    @GetMapping("/historial")
    public ResponseEntity<?> obtenerHistorialCompras(HttpSession session) {
        Usuario usuarioActual = (Usuario) session.getAttribute("usuario");
        String identificacionEnSesion = null;
        Long usuarioId = null;
        if (usuarioActual != null) {
            usuarioId = usuarioActual.getId();
        } else {
            String userEmail = (String) session.getAttribute("userEmail");
            identificacionEnSesion = (String) session.getAttribute("identificacion");
            if (userEmail == null || identificacionEnSesion == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "No hay sesión activa o identificador del usuario."));
            }
        }
        try {
            List<Transaccion> transacciones;
            if (usuarioActual != null) {
                transacciones = transaccionServiceAPI.findByUsuarioId(usuarioId);
            } else {
                transacciones = transaccionServiceAPI.findByIdentificacion(identificacionEnSesion);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("transacciones", transacciones);
            if (usuarioActual != null) {
                response.put("usuario", Map.of(
                        "id", usuarioActual.getId(),
                        "login", usuarioActual.getLoginUsrio(),
                        "correo", usuarioActual.getCorreoUsuario()
                ));
            } else {
                response.put("usuario", Map.of(
                        "identificacion_en_sesion", identificacionEnSesion,
                        "correo_en_sesion", session.getAttribute("userEmail")
                ));
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al obtener el historial: " + e.getMessage()));
        }
    }

    /**
     * NUEVO FLUJO: crea VENTA primero, luego TRANSACCION (id_compra = venta.id) y DETALLE_VENTA.
     * Acepta valores desde el front (idCliente, valorDscto, valorIva, valorVenta) o los calcula si no vienen.
     */
    @Transactional
    @PostMapping("/realizarCompra")
    public ResponseEntity<?> realizarCompra(@RequestBody Map<String, Object> datosCompra, HttpSession session) {
        try {
            // 1) Usuario autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("usuario");
            if (usuarioActual == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no autenticado");
            }

            // 2) Items del carrito
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) datosCompra.get("items");
            if (items == null || items.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Items vacíos"));
            }

            // 3) Resolver idCliente y totales (vienen del front o se calculan)
            Integer idCliente = readInt(datosCompra.get("idCliente")); // puede venir del front
            Integer valorDscto = defaultInt(datosCompra.getOrDefault("valorDscto", 0), 0);
            Integer valorIva = readInt(datosCompra.get("valorIva"));
            Integer valorVenta = readInt(datosCompra.get("valorVenta"));

            // Calcular subtotal desde items
            long subtotal = 0L;
            for (Map<String, Object> item : items) {
                int cantidad = Integer.parseInt(item.get("cantidad").toString());
                int precioUnitario = Integer.parseInt(item.get("precioUnitario").toString());
                subtotal += (long) cantidad * (long) precioUnitario;
            }

            // Si no vino idCliente en el body, puedes resolverlo aquí desde la sesión si tu modelo lo permite.
            // Por ahora, exigimos que llegue:
            if (idCliente == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "idCliente es requerido"));
            }

            // Si no vienen IVA/VENTA, calcular
            if (valorIva == null) {
                valorIva = (int) Math.round(subtotal * 0.19); // ajusta regla si aplica
            }
            if (valorVenta == null) {
                valorVenta = (int) (subtotal + valorIva - valorDscto);
            }

            // 4) Crear VENTA primero
            Venta venta = new Venta();
            venta.setEstado((byte) 1);
            venta.setFechaVenta(new Date(System.currentTimeMillis())); // DATE (yyyy-MM-dd)
            venta.setUsuario(usuarioActual);  // FK a cliente
            venta.setValorDscto(valorDscto);
            venta.setValorIva(valorIva);
            venta.setValorVenta(valorVenta);
            venta = ventaServiceAPI.save(venta); // <<<<< ahora tenemos venta.getId()

            // 5) Crear TRANSACCION enlazada a la venta (eliminar hardcode 1)
            Transaccion transaccion = new Transaccion();
            transaccion.setFechaHora(new java.util.Date());
            transaccion.setEstado((byte) 1); // 1 = Completada
            transaccion.setIdCompra(venta.getId().intValue()); // <<<<<< ENLACE CORRECTO

            String identificacionForm = (String) datosCompra.get("identificacion");
            transaccion.setIdentificacion(identificacionForm);
            transaccion.setUsuario(usuarioActual);

            transaccion.setIdBanco((String) datosCompra.get("idBanco"));
            transaccion.setIdFranquicia((String) datosCompra.get("idFranquicia"));
            if (datosCompra.get("idMetodoPago") != null) {
                transaccion.setIdMetodoPago(Short.parseShort(datosCompra.get("idMetodoPago").toString()));
            }
            transaccion.setNumTarjeta((String) datosCompra.get("numTarjeta"));

            // Usar el total final para valor de la transacción (o tu regla)
            transaccion.setValorTx(valorVenta);

            // Guardar transacción
            transaccion = transaccionServiceAPI.save(transaccion);

            // 6) Crear DETALLES y descontar stock
            List<DetalleVenta> detalles = new ArrayList<>();
            for (Map<String, Object> item : items) {
                int cantidad = Integer.parseInt(item.get("cantidad").toString());
                int precioUnitario = Integer.parseInt(item.get("precioUnitario").toString());
                Long idProducto = Long.parseLong(item.get("idProducto").toString());

                // Descontar existencias
                productoServiceAPI.descontarExistencias(idProducto, cantidad);

                // Crear detalle
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdTransaccion(transaccion.getId());
                detalle.setIdProducto(idProducto);
                // Tu entidad usaba "setCantidad" en el controlador original; lo mantenemos
                detalle.setCantidad(cantidad);
                detalle.setPrecioUnitario((double) precioUnitario);
                detalle.setSubtotal((double) (cantidad * precioUnitario));
                detalleVentaServiceAPI.save(detalle);

                detalles.add(detalle);
                System.out.println("idCliente recibido: " + datosCompra.get("idCliente"));


            }

            // 7) (Opcional) Generar/actualizar info de método de pago (se mantiene tu lógica)
// ---- Bloque seguro para construir y guardar MetodoPago ----
            MetodoPago metodoPago = new MetodoPago();

// Normaliza el tipo de pago (Short -> boolean)
            Short idMp = transaccion.getIdMetodoPago();
            boolean esTarjeta = (idMp != null && idMp.shortValue() == (short) 1);

            metodoPago.setTipoPago(esTarjeta ? "Tarjeta" : "PSE");
            metodoPago.setEstado("Completado");

// Construir referencia de forma segura
            String referencia;
            String numTarjeta = transaccion.getNumTarjeta();

            if (esTarjeta && numTarjeta != null && !numTarjeta.isBlank()) {
                String last4;
                if (numTarjeta.length() >= 4) {
                    last4 = numTarjeta.substring(numTarjeta.length() - 4);
                } else {
                    // Si por alguna razón el número es más corto, usamos todo
                    last4 = numTarjeta;
                }
                referencia = "****" + last4;
            } else {
                // Para PSE u otros métodos usamos el banco si viene, o N/A
                String idBanco = transaccion.getIdBanco();
                referencia = (idBanco != null && !idBanco.isBlank()) ? idBanco : "N/A";
            }

            metodoPago.setReferencia(referencia);

// Persistir (si tu intención es guardar un registro por transacción)
            metodoPagoServiceAPI.save(metodoPago);

            // 8) Enviar correo (si aplica)
            new Mail().sendPurchaseConfirmation(transaccion, usuarioActual.getCorreoUsuario());

            // 9) Respuesta
            Map<String, Object> body = new HashMap<>();
            body.put("success", true);
            body.put("message", "OK");
            body.put("ventaId", venta.getId());
            body.put("transaccion", transaccion);
            return ResponseEntity.ok(body);

        } catch (Exception e) {
            e.printStackTrace();
            // @Transactional garantiza rollback si hay RuntimeException
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al procesar la compra: " + e.getMessage()));
        }
    }

    // ======= Helpers de parsing seguros =======
    private Integer readInt(Object value) {
        if (value == null) return null;
        try {
            if (value instanceof Number) return ((Number) value).intValue();
            String s = value.toString().trim();
            if (s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer defaultInt(Object value, int def) {
        Integer v = readInt(value);
        return v == null ? def : v;
    }

}