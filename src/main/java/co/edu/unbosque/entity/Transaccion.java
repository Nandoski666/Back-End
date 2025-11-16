package co.edu.unbosque.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "transaccion")
public class Transaccion implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "estado")
    private byte estado;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_hora")
    private Date fechaHora;

    @Column(name = "id_banco")
    private String idBanco;

    @Column(name = "id_compra")
    private int idCompra;

    @Column(name = "id_franquicia")
    private String idFranquicia;

    @Column(name = "id_metodo_pago")
    private short idMetodoPago;

    @Column(name = "identificacion")
    private String identificacion;

    @Column(name = "num_tarjeta")
    private String numTarjeta;

    @Column(name = "valor_tx")
    private Integer valorTx;

    // Esta relación es ManyToOne y debe ignorarse al serializar a JSON
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @JsonIgnore
    private Usuario usuario;

    public Transaccion() {
    }

    // Getters y setters de todos los campos excepto usuario:
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public byte getEstado() {
        return estado;
    }

    public void setEstado(byte estado) {
        this.estado = estado;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getIdBanco() {
        return idBanco;
    }

    public void setIdBanco(String idBanco) {
        this.idBanco = idBanco;
    }

    public int getIdCompra() {
        return idCompra;
    }

    public void setIdCompra(int idCompra) {
        this.idCompra = idCompra;
    }

    public String getIdFranquicia() {
        return idFranquicia;
    }

    public void setIdFranquicia(String idFranquicia) {
        this.idFranquicia = idFranquicia;
    }

    public short getIdMetodoPago() {
        return idMetodoPago;
    }

    public void setIdMetodoPago(short idMetodoPago) {
        this.idMetodoPago = idMetodoPago;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getNumTarjeta() {
        return numTarjeta;
    }

    public void setNumTarjeta(String numTarjeta) {
        this.numTarjeta = numTarjeta;
    }

    public Integer getValorTx() {
        return valorTx;
    }

    public void setValorTx(Integer valorTx) {
        this.valorTx = valorTx;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
