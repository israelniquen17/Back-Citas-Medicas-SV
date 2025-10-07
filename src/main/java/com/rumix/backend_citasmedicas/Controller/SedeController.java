package com.rumix.backend_citasmedicas.Controller;




import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.entidad.Sede;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IMedicoRepository;
import com.rumix.backend_citasmedicas.repository.ISedeRepository;
import com.rumix.backend_citasmedicas.service.SedeService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/sedes")
@CrossOrigin(origins = "http://localhost:4200") // Ajusta el puerto si usas otro
public class SedeController {

    @Autowired
    private SedeService sedeService;

    @Autowired
    private ISedeRepository sedeRepository;

    @Autowired
    private IMedicoRepository medicoRepository;

    @Autowired
    private ICitaRepository citaRepository;

    @GetMapping
    public ResponseEntity<List<Sede>> listarSedes() {
        return ResponseEntity.ok(sedeService.listarSedes());
    }

    @PostMapping
    public ResponseEntity<Sede> registrarSede(@RequestBody Sede sede) {
        try {
            Sede nuevaSede = sedeService.guardarSede(sede);
            return ResponseEntity.ok(nuevaSede);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
@PutMapping("/alta/{id}")
public ResponseEntity<String> darDeAlta(@PathVariable Long id) {
    sedeService.cambiarEstado(id, true);
    return ResponseEntity.ok("Sede activada nuevamente."); // Esto devuelve un String plano
}


@PutMapping("/dar-baja/{id}")
public ResponseEntity<String> darDeBaja(@PathVariable Long id) {
    Optional<Sede> optionalSede = sedeRepository.findById(id);

    if (optionalSede.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Sede no encontrada.");
    }

    Sede sede = optionalSede.get();

    // 🔍 Verifica si existen citas próximas
    Long cantidadCitasProximas = citaRepository.contarCitasPendientesPorSede(sede.getId());

    if (cantidadCitasProximas != null && cantidadCitasProximas > 0) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("No se puede dar de baja la sede porque tiene citas próximas.");
    }

    // 🔄 Desvincular médicos
    List<Medico> medicos = medicoRepository.findBySedeId(sede.getId());
    for (Medico m : medicos) {
        m.setSede(null);
        medicoRepository.save(m);
    }

    sede.setActivo(false);
    sedeRepository.save(sede);

    return ResponseEntity.ok("Sede dada de baja correctamente.");
}


}
