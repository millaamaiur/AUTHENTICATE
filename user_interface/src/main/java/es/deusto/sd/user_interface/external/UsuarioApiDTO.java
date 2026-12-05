package es.deusto.sd.user_interface.external;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

import es.deusto.sd.user_interface.entity.Employee;

public class UsuarioApiDTO {
    private String nombre;
    private String apellidos;
    private String dni;
    private String idTrabajador;
    private String vectorBiometrico;
    private Boolean estado;
    private LocalDateTime fecAlta;
    private LocalDateTime fecBaja;

    public UsuarioApiDTO(String nombre, String apellidos, String dni, String idTrabajador, String vectorBiometrico,
            Boolean estado, LocalDateTime fecAlta, LocalDateTime fecBaja) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.idTrabajador = idTrabajador;
        this.vectorBiometrico = vectorBiometrico;
        this.estado = estado;
        this.fecAlta = fecAlta;
        this.fecBaja = fecBaja;
    }

    public UsuarioApiDTO() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(String idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public String getVectorBiometrico() {
        return vectorBiometrico;
    }

    public void setVectorBiometrico(String vectorBiometrico) {
        this.vectorBiometrico = vectorBiometrico;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecAlta() {
        return fecAlta;
    }

    public void setFecAlta(LocalDateTime fecAlta) {
        this.fecAlta = fecAlta;
    }

    public LocalDateTime getFecBaja() {
        return fecBaja;
    }

    public void setFecBaja(LocalDateTime fecBaja) {
        this.fecBaja = fecBaja;
    }

    private UsuarioApiDTO toApiDto(Employee employee) {
        String vectorTexto = employee.biometricVector() == null ? null
                : employee.biometricVector().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));

        return new UsuarioApiDTO(
                employee.name(),
                employee.surname(),
                employee.nationalId(),
                employee.authenticateId(),
                vectorTexto,
                null, null, null);
    }
}
