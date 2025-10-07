package com.rumix.backend_citasmedicas.Controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.rumix.backend_citasmedicas.entidad.Cita.EstadoCita;
import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.entidad.Usuario;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IMedicoRepository;
import com.rumix.backend_citasmedicas.repository.IUsuarioRepository;
import com.rumix.backend_citasmedicas.service.IMedicoService;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    @Autowired private IMedicoService service;
    @Autowired private IMedicoRepository repository;
    @Autowired private ICitaRepository citaRepository;
    @Autowired private IUsuarioRepository usuarioRepository;
    @GetMapping
    public List<Medico> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medico> obtener(@PathVariable Long id) {
        return service.buscarPorId(id)
                      .map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }
@PostMapping
public ResponseEntity<?> crear(@RequestBody Medico medico) {
    // Validación cruzada con médicos
    if (repository.findByDni(medico.getDni()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El DNI ya está registrado como médico"));
    }

    // Validación cruzada con usuarios
    if (usuarioRepository.findByDni(medico.getDni()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El DNI ya está registrado como usuario"));
    }

    if (repository.findByCorreoElectronico(medico.getCorreoElectronico()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El correo ya está registrado como médico"));
    }

    if (usuarioRepository.findByCorreoElectronico(medico.getCorreoElectronico()) != null) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El correo ya está registrado como usuario"));
    }

    if (repository.findByNumeroCelular(medico.getNumeroCelular()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El número de celular ya está en uso por otro médico"));
    }

    if (usuarioRepository.findByNumeroCelular(medico.getNumeroCelular()) != null) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El número de celular ya está en uso por otro usuario"));
    }

    Medico nuevo = service.guardar(medico);
    return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
}


    @PutMapping("/{id}")
public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Medico m) {
    Optional<Medico> opt = service.buscarPorId(id);
    if (opt.isEmpty()) return ResponseEntity.notFound().build();

    // Verificar si tiene citas pendientes
    boolean tieneCitasPendientes = citaRepository.existsByMedicoIdAndEstado(id, EstadoCita.proxima);
    if (tieneCitasPendientes) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("error", "No se puede editar al médico porque tiene citas pendientes."));
    }

    Medico existente = opt.get();

    // --- VALIDACIONES: solo chequear campos que cambian ---

    // 1) DNI: si cambia, verificar que no exista en otro médico ni en usuarios
    if (m.getDni() != null && !m.getDni().equals(existente.getDni())) {
        // verificar en médicos
        Optional<Medico> medPorDni = repository.findByDni(m.getDni());
        if (medPorDni.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El DNI ya está registrado como médico."));
        }
        // verificar en usuarios
        Usuario usuarioPorDni = usuarioRepository.findByDni(m.getDni()).orElse(null);
        if (usuarioPorDni != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El DNI ya está registrado como usuario."));
        }
        existente.setDni(m.getDni());
    }

    // 2) Correo: si cambia, verificar duplicado (médico o usuario)
    if (m.getCorreoElectronico() != null && !m.getCorreoElectronico().equals(existente.getCorreoElectronico())) {
        Optional<Medico> medPorCorreo = repository.findByCorreoElectronico(m.getCorreoElectronico());
        if (medPorCorreo.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El correo ya está registrado como médico."));
        }
        Usuario usuarioPorCorreo = usuarioRepository.findByCorreoElectronico(m.getCorreoElectronico());
        if (usuarioPorCorreo != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El correo ya está registrado como usuario."));
        }
        existente.setCorreoElectronico(m.getCorreoElectronico());
    }

    // 3) Celular: si cambia, verificar duplicado (médico o usuario)
    if (m.getNumeroCelular() != null && !m.getNumeroCelular().equals(existente.getNumeroCelular())) {
        Optional<Medico> medPorCel = repository.findByNumeroCelular(m.getNumeroCelular());
        if (medPorCel.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El número de celular ya está registrado como médico."));
        }
        Usuario usuarioPorCel = usuarioRepository.findByNumeroCelular(m.getNumeroCelular());
        if (usuarioPorCel != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El número de celular ya está registrado como usuario."));
        }
        existente.setNumeroCelular(m.getNumeroCelular());
    }

    // --- Actualizar los demás campos (siempre permitidos) ---
    existente.setNombres(m.getNombres());
    existente.setApellidos(m.getApellidos());
    existente.setSexo(m.getSexo());
    existente.setFechaNacimiento(m.getFechaNacimiento());
    existente.setHorariosAtencion(m.getHorariosAtencion());
    existente.setEspecialidad(m.getEspecialidad());
    existente.setSede(m.getSede());
    existente.setActivo(m.getActivo());

    // Guardar (usamos repository.save para evitar validaciones extra en service.guardar)
    Medico actualizado = repository.save(existente);
    return ResponseEntity.ok(actualizado);
}



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (service.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/por-especialidad/{nombre}")
    public List<Medico> porEspecialidad(@PathVariable String nombre) {
        return service.buscarPorEspecialidad(nombre);
    }

    @GetMapping("/dni/{dni}")
public ResponseEntity<Medico> obtenerPorDni(@PathVariable String dni) {
    Optional<Medico> medicoOpt = repository.findByDni(dni);
    if (medicoOpt.isPresent()) {
        return ResponseEntity.ok(medicoOpt.get());
    } else {
        return ResponseEntity.notFound().build();
    }
}
@GetMapping("/correo/{correo}")
public ResponseEntity<Medico> obtenerPorCorreo(@PathVariable String correo) {
    Optional<Medico> medicoOpt = repository.findByCorreoElectronico(correo);
    return medicoOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
}

@GetMapping("/celular/{celular}")
public ResponseEntity<Medico> obtenerPorCelular(@PathVariable String celular) {
    Optional<Medico> medicoOpt = repository.findByNumeroCelular(celular);
    return medicoOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
}

@GetMapping("/por-sede/{id}")
public List<Medico> buscarPorSede(@PathVariable Long id) {
    return service.buscarPorSedeId(id);
}
@GetMapping("/por-especialidad-id/{id}")
public List<Medico> buscarPorEspecialidadId(@PathVariable Long id) {
    return service.buscarPorEspecialidadId(id);
}

@GetMapping("/por-especialidad-y-sede")
public List<Medico> buscarPorEspecialidadYSede(
    @RequestParam Long idEspecialidad,
    @RequestParam Long idSede
) {
    return repository.findByEspecialidadIdAndSedeId(idEspecialidad, idSede);
}

@PutMapping("/{id}/estado")
public ResponseEntity<?> actualizarEstado(@PathVariable Long id) {
    try {
        String mensaje = service.cambiarEstadoMedico(id);
        return ResponseEntity.ok().body(Map.of("mensaje", mensaje)); // <-- JSON válido
    } catch (ResponseStatusException ex) {
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(Map.of("error", ex.getReason())); // <-- también JSON en error
    }
}


}
