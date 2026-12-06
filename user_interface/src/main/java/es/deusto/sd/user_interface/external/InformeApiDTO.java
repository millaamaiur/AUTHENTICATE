package es.deusto.sd.user_interface.external;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class InformeApiDTO {
    private List<String> altas;
    private List<String> bajas;
    private Map<String, Integer> fichajesCorrectosPorTrabajador;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Map<String, List<FichajeApiDTO>> fichajesPorTrabajador;

    public InformeApiDTO() {
    }

    public InformeApiDTO(List<String> altas, List<String> bajas, Map<String, Integer> fichajesCorrectosPorTrabajador,
            LocalDate fechaInicio, LocalDate fechaFin, Map<String, List<FichajeApiDTO>> fichajesPorTrabajador) {
        this.altas = altas;
        this.bajas = bajas;
        this.fichajesCorrectosPorTrabajador = fichajesCorrectosPorTrabajador;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fichajesPorTrabajador = fichajesPorTrabajador;
    }

    public List<String> getAltas() {
        return altas;
    }

    public void setAltas(List<String> altas) {
        this.altas = altas;
    }

    public List<String> getBajas() {
        return bajas;
    }

    public void setBajas(List<String> bajas) {
        this.bajas = bajas;
    }

    public Map<String, Integer> getFichajesCorrectosPorTrabajador() {
        return fichajesCorrectosPorTrabajador;
    }

    public void setFichajesCorrectosPorTrabajador(Map<String, Integer> fichajesCorrectosPorTrabajador) {
        this.fichajesCorrectosPorTrabajador = fichajesCorrectosPorTrabajador;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Map<String, List<FichajeApiDTO>> getFichajesPorTrabajador() {
        return fichajesPorTrabajador;
    }

    public void setFichajesPorTrabajador(Map<String, List<FichajeApiDTO>> fichajesPorTrabajador) {
        this.fichajesPorTrabajador = fichajesPorTrabajador;
    }
}
