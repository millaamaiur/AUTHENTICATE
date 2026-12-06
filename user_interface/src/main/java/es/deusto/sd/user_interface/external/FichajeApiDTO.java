package es.deusto.sd.user_interface.external;

import java.time.LocalDateTime;

public class FichajeApiDTO {
    private String idTrabajador;
    private String idEdificio;
    private String idPuerta;
    private LocalDateTime timestamp;
    private String tipo;

    public FichajeApiDTO() {
    }

    public FichajeApiDTO(String idTrabajador, String idEdificio, String idPuerta, LocalDateTime timestamp,
            String tipo) {
        this.idTrabajador = idTrabajador;
        this.idEdificio = idEdificio;
        this.idPuerta = idPuerta;
        this.timestamp = timestamp;
        this.tipo = tipo;
    }

    public String getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(String idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public String getIdEdificio() {
        return idEdificio;
    }

    public void setIdEdificio(String idEdificio) {
        this.idEdificio = idEdificio;
    }

    public String getIdPuerta() {
        return idPuerta;
    }

    public void setIdPuerta(String idPuerta) {
        this.idPuerta = idPuerta;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
