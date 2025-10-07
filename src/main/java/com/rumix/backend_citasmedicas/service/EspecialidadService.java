package com.rumix.backend_citasmedicas.service;

import com.rumix.backend_citasmedicas.entidad.Especialidad;
import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IEspecialidadRepository;
import com.rumix.backend_citasmedicas.repository.IMedicoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EspecialidadService {

    @Autowired
    private IEspecialidadRepository especialidadRepository;

    @Autowired
    private IMedicoRepository medicoRepository;

    // Método para listar todas
    public List<Especialidad> listarEspecialidades() {
        return especialidadRepository.findAll();
    }

    // Guardar nueva especialidad
    public Especialidad guardarEspecialidad(Especialidad especialidad) {
        return especialidadRepository.save(especialidad);
    }

    // Cambiar estado (alta o baja)
    public void cambiarEstado(Long id, boolean estado) {
        Especialidad especialidad = especialidadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Especialidad no encontrada con ID: " + id));
        especialidad.setActivo(estado);
        especialidadRepository.save(especialidad);
    }

@Autowired
private ICitaRepository citaRepository;

public Especialidad darDeBaja(Long id) {
    Especialidad especialidad = especialidadRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Especialidad no encontrada con ID: " + id));

    // Verifica si hay citas agendadas (estado 'proxima')
    Long citasPendientes = citaRepository.contarCitasPendientesPorEspecialidad(id);
    if (citasPendientes != null && citasPendientes > 0) {
        throw new RuntimeException("No se puede dar de baja la especialidad porque tiene citas pendientes.");
    }

    // Cambia el estado a inactivo
    especialidad.setActivo(false);
    especialidadRepository.save(especialidad);

    // Quita la especialidad de los médicos que la tengan
    List<Medico> medicos = medicoRepository.findByEspecialidadId(id);
    for (Medico medico : medicos) {
        medico.setEspecialidad(null); // desvincula
    }
    medicoRepository.saveAll(medicos);

    return especialidad;
}


public Long contarCitasActivasPorEspecialidad(Long idEspecialidad) {
    return citaRepository.contarCitasPendientesPorEspecialidad(idEspecialidad);
}
public Especialidad obtenerPorId(Long id) {
    return especialidadRepository.findById(id).orElse(null);
}

public Long contarMedicosPorEspecialidad(Long especialidadId) {
    return medicoRepository.countByEspecialidadId(especialidadId);
}

}
