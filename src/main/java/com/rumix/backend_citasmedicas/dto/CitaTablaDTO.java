package com.rumix.backend_citasmedicas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CitaTablaDTO {
    private Long id;
   private String nombrePaciente;
    private String dni;
    private String fecha;
    private String turno;
    private String estado;
    private String nombreMedico;
    private String especialidad;
    private String sede;
    private String horario;
    private Long idMedico;
}
