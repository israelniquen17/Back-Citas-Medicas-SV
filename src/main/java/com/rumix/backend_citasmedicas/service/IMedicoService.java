package com.rumix.backend_citasmedicas.service;

import java.util.List;
import java.util.Optional;
import com.rumix.backend_citasmedicas.entidad.Medico;

public interface IMedicoService {
    List<Medico> listarTodos();
    Optional<Medico> buscarPorId(Long id);
    Optional<Medico> buscarPorDni(String dni);
    Medico guardar(Medico medico);
    void eliminar(Long id);
    List<Medico> buscarPorEspecialidad(String nombreEspecialidad);
    List<Medico> buscarPorSedeId(Long sedeId);
    List<Medico> buscarPorEspecialidadId(Long id); 
    List<Medico> buscarPorEspecialidadNombre(String nombre); 
    String cambiarEstadoMedico(Long idMedico);

}
