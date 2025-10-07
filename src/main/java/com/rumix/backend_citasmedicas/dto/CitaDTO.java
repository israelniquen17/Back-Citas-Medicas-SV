package com.rumix.backend_citasmedicas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaDTO {
    
    private String dni;
    private Long idMedico;
    private Long idSede;
    private Long idEspecialidad;
    private LocalDate fecha;
    private String turno; // Mañana, Tarde, Noche
    private LocalTime horario;

}
