package Funcionamiento;

import java.time.LocalDate;

/**
 * Entidad que representa a un usuario, incluyendo su estado de bloqueo por retrasos.
 * 
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class Usuario {
    private String codigo;
    private String nombre;
    private String correo;
    private boolean bloqueado; // Estado de bloqueo por mora
    private LocalDate fechaRegistro;

    /** Usuario nuevo: la fecha de registro es hoy. */
    public Usuario(String codigo, String nombre, String correo) {
        this(codigo, nombre, correo, LocalDate.now());
    }

    /** Constructor para restaurar un usuario guardado (si la fecha es null se usa hoy). */
    public Usuario(String codigo, String nombre, String correo, LocalDate fechaRegistro) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
        this.bloqueado = false;
        this.fechaRegistro = (fechaRegistro != null) ? fechaRegistro : LocalDate.now();
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public boolean isBloqueado() { return bloqueado; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCorreo(String correo) { this.correo = correo; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }

    public String getEstadoTexto() {
        return bloqueado ? "Bloqueado (Mora)" : "Activo";
    }
}