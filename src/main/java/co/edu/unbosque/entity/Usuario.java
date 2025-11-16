package co.edu.unbosque.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;

@Entity
@Table(name = "usuario")    // Nombre real de la tabla
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    // Marcamos el id como clave primaria y auto-generado
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "login_usrio")
    private String loginUsrio;

    @Column(name = "clave_usrio")
    private String claveUsrio;

    @Column(name = "correo_usuario")
    private String correoUsuario;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fcha_ultma_clave")
    private Date fchaUltmaClave;

    @Column(name = "intentos")
    private int intentos;

    @Column(name = "id_tipo_usuario")
    private long idTipoUsuario;

    @Column(name = "estado")
    private byte estado;

    public Usuario() {
    }

    // --- Getters y setters ---

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getLoginUsrio() {
        return loginUsrio;
    }
    public void setLoginUsrio(String loginUsrio) {
        this.loginUsrio = loginUsrio;
    }	

    public String getClaveUsrio() {
        return claveUsrio;
    }
    public void setClaveUsrio(String claveUsrio) {
        this.claveUsrio = claveUsrio;
    }

    public String getCorreoUsuario() {
        return correoUsuario;
    }
    public void setCorreoUsuario(String correoUsuario) {
        this.correoUsuario = correoUsuario;
    }

    public Date getFchaUltmaClave() {
        return fchaUltmaClave;
    }
    public void setFchaUltmaClave(Date fchaUltmaClave) {
        this.fchaUltmaClave = fchaUltmaClave;
    }

    public int getIntentos() {
        return intentos;
    }
    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    public long getIdTipoUsuario() {
        return idTipoUsuario;
    }
    public void setIdTipoUsuario(Long idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public byte getEstado() {
        return estado;
    }
    public void setEstado(byte estado) {
        this.estado = estado;
    }
}
