package com.rumix.backend_citasmedicas.dto;

import java.time.LocalDate;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReporteSemanalDTO {
    private LocalDate fecha;
    private String usuario;
    private String medico;
    private String especialidad;
    private long total;

    public ReporteSemanalDTO(LocalDate fecha, String usuario, String medico, String especialidad, long total) {
        this.fecha = fecha;
        this.usuario = usuario;
        this.medico = medico;
        this.especialidad = especialidad;
        this.total = total;
    }

    public ReporteSemanalDTO(LocalDate fecha, String medico, String especialidad, long total) {
        this.fecha = fecha;
        this.medico = medico;
        this.especialidad = especialidad;
        this.total = total;
    }

    public LocalDate getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
    public String getMedico() { return medico; }
    public String getEspecialidad() { return especialidad; }
    public long getTotal() { return total; }
}
