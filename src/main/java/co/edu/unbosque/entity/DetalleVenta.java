package co.edu.unbosque.entity;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The persistent class for the detalle_venta database table.
 * 
 */
@Entity
@Table(name = "detalle_venta")
public class DetalleVenta implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "id_transaccion")
	private Long idTransaccion;

	@Column(name = "id_producto")
	private Long idProducto;

	@Column(name = "cant_comp")
	private Integer cantComp;

	@Column(name = "precio_unitario")
	private Double precioUnitario;

	@Column(name = "subtotal")
	private Double subtotal;

	public DetalleVenta() {
	}

	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getIdTransaccion() {
		return this.idTransaccion;
	}

	public void setIdTransaccion(Long idTransaccion) {
		this.idTransaccion = idTransaccion;
	}

	public Long getIdProducto() {
		return this.idProducto;
	}

	public void setIdProducto(Long idProducto) {
		this.idProducto = idProducto;
	}

	public Integer getCantComp() {
		return this.cantComp;
	}

	public void setCantComp(Integer cantComp) {
		this.cantComp = cantComp;
	}

	// For backward compatibility with existing code
	public Integer getCantidad() {
		return this.cantComp;
	}

	public void setCantidad(Integer cantidad) {
		this.cantComp = cantidad;
	}

	public Double getPrecioUnitario() {
		return this.precioUnitario;
	}

	public void setPrecioUnitario(Double precioUnitario) {
		this.precioUnitario = precioUnitario;
	}

	public Double getSubtotal() {
		return this.subtotal;
	}

	public void setSubtotal(Double subtotal) {
		this.subtotal = subtotal;
	}

}