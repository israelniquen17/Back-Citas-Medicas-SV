package com.rumix.backend_citasmedicas.service;

import com.rumix.backend_citasmedicas.dto.CitaDTO;
import com.rumix.backend_citasmedicas.dto.CitaTablaDTO;
import com.rumix.backend_citasmedicas.entidad.Cita;

import java.time.LocalDate;
import java.util.List;

public interface ICitaService {
    Cita guardar(Cita cita);
    List<Cita> listar();
    Cita convertirYGuardar(CitaDTO dto);
    List<Cita> listarPorDni(String dni);
    List<CitaTablaDTO> listarCitasTabla(); // ← Nuevo método
    List<CitaTablaDTO> listarPorNombreODniYEstado(String criterio, String estado);
     List<String> obtenerHorariosOcupadosporturno(Long idMedico, String fecha, String turno, String dni);
     List<String> obtenerHorariosOcupados(Long idMedico, String fecha, String turno);
    void actualizarCitasFinalizadas();
    List<Object[]> contarCitasPorEspecialidadEntreFechas(LocalDate inicio, LocalDate fin);

    
}
