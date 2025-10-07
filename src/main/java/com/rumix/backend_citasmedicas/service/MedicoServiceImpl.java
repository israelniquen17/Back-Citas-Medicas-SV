package com.rumix.backend_citasmedicas.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.rumix.backend_citasmedicas.entidad.Cita;
import com.rumix.backend_citasmedicas.entidad.Especialidad;
import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IEspecialidadRepository;
import com.rumix.backend_citasmedicas.repository.IMedicoRepository;
import com.rumix.backend_citasmedicas.repository.IUsuarioRepository;



@Service
public class MedicoServiceImpl implements IMedicoService {

    @Autowired private IMedicoRepository medicoRepo;
    @Autowired private IEspecialidadRepository espRepo;
    @Autowired private ICitaRepository citaRepository;
    @Autowired private IUsuarioRepository usuarioRepository;
    @Override
    public List<Medico> listarTodos() {
        return medicoRepo.findAll();
    }

    @Override
    public Optional<Medico> buscarPorId(Long id) {
        return medicoRepo.findById(id);
    }

    @Override
    public Optional<Medico> buscarPorDni(String dni) {
        return medicoRepo.findByDni(dni);
    }



    @Override
    public void eliminar(Long id) {
        medicoRepo.deleteById(id);
    }

    @Override
    public List<Medico> buscarPorEspecialidad(String nombre) {
        return medicoRepo.findByEspecialidadNombre(nombre);
    }
public Medico crearMedico(Medico medico) {
    if (medicoRepo.findByDni(medico.getDni()).isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado como médico.");
    }
    if (usuarioRepository.findByDni(medico.getDni()).isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado como usuario.");
    }
    return medicoRepo.save(medico);
}

    @Override
    public List<Medico> buscarPorSedeId(Long sedeId) {
        return medicoRepo.findBySedeIdAndActivoTrue(sedeId);
    }

@Override
public List<Medico> buscarPorEspecialidadNombre(String nombre) {
    return medicoRepo.findByEspecialidadNombre(nombre);
}

@Override
public List<Medico> buscarPorEspecialidadId(Long id) {
    return medicoRepo.findByEspecialidadId(id);
}
    @Override
    public String cambiarEstadoMedico(Long idMedico) {
        List<Cita> citas = citaRepository
            .findByMedicoIdAndFechaPosteriorAFechaActual(idMedico);

        if (!citas.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede dar de baja. El médico tiene citas pendientes."
            );
        }

        // 2️⃣ Cambiamos el estado
        Medico medico = medicoRepo.findById(idMedico)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Médico no encontrado"
            ));

        medico.setActivo(!medico.getActivo());
        medicoRepo.save(medico);

        return "Estado actualizado correctamente";
    }


@Override
public Medico guardar(Medico medico) {
    // Verifica si el DNI ya existe en médicos
    if (medicoRepo.findByDni(medico.getDni()).isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado como médico.");
    }

    // Verifica si el DNI ya existe en usuarios normales
    if (usuarioRepository.findByDni(medico.getDni()).isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado como usuario.");
    }

    Especialidad esp = espRepo.findById(medico.getEspecialidad().getId())
        .orElseThrow(() -> new RuntimeException("Especialidad no encontrada"));

    medico.setEspecialidad(esp);
    return medicoRepo.save(medico);
}

}
