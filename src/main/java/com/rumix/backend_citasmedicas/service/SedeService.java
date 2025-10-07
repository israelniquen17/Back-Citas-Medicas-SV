package com.rumix.backend_citasmedicas.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.entidad.Sede;
import com.rumix.backend_citasmedicas.repository.IMedicoRepository;
import com.rumix.backend_citasmedicas.repository.ISedeRepository;
@Service
public class SedeService {

    @Autowired
    private ISedeRepository sedeRepository;
        @Autowired
    private IMedicoRepository medicoRepository;


    public List<Sede> listarSedes() {
        return sedeRepository.findAll();
    }

    public Sede guardarSede(Sede sede) {
        if (sedeRepository.existsByNombre(sede.getNombre())) {
            throw new RuntimeException("Ya existe una sede con ese nombre.");
        }
        return sedeRepository.save(sede);
    }
    public void cambiarEstado(Long id, boolean nuevoEstado) {
    Sede sede = sedeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Sede no encontrada con ID: " + id));
    sede.setActivo(nuevoEstado);
    sedeRepository.save(sede);
}
public Sede darDeBaja(Long id) {
    Sede sede = sedeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Sede no encontrada con ID: " + id));

    sede.setActivo(false);
    sedeRepository.save(sede);

    // Buscar médicos con esta sede
    List<Medico> medicos = medicoRepository.findBySedeId(id);
    for (Medico medico : medicos) {
        medico.setSede(null); // desvincula la sede
    }
    medicoRepository.saveAll(medicos);

    return sede;
}


}

