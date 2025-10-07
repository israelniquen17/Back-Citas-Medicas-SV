package com.rumix.backend_citasmedicas.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rumix.backend_citasmedicas.entidad.Especialidad;
import com.rumix.backend_citasmedicas.service.EspecialidadService;

@RestController
@RequestMapping("/api/especialidades")
@CrossOrigin(origins = "http://localhost:4200") // Ajusta si es necesario
public class EspecialidadController {

    @Autowired
    private EspecialidadService especialidadService;

    @GetMapping
    public ResponseEntity<List<Especialidad>> obtenerTodas() {
        return ResponseEntity.ok(especialidadService.listarEspecialidades());
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Especialidad especialidad) {
        try {
            Especialidad nueva = especialidadService.guardarEspecialidad(especialidad);
            return ResponseEntity.ok(nueva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{id}/baja")
    public ResponseEntity<?> darDeBaja(@PathVariable Long id) {
        Especialidad especialidad = especialidadService.obtenerPorId(id);
        if (especialidad == null) {
            return ResponseEntity.notFound().build();
        }

        Long citasActivas = especialidadService.contarCitasActivasPorEspecialidad(id);
        if (citasActivas != null && citasActivas > 0) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "No se puede dar de baja la especialidad porque tiene citas activas."));
        }

        Long medicosRegistrados = especialidadService.contarMedicosPorEspecialidad(id);
        if (medicosRegistrados != null && medicosRegistrados > 0) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "No se puede dar de baja la especialidad porque tiene médicos registrados."));
        }

        especialidadService.cambiarEstado(id, false);
        return ResponseEntity.ok(Map.of("mensaje", "Especialidad dada de baja correctamente."));
    }

    @PutMapping("/{id}/alta")
    public ResponseEntity<?> darDeAlta(@PathVariable Long id) {
        Especialidad especialidad = especialidadService.obtenerPorId(id);
        if (especialidad == null) {
            return ResponseEntity.notFound().build();
        }

        especialidadService.cambiarEstado(id, true);
        return ResponseEntity.ok(Map.of("mensaje", "Especialidad dada de alta correctamente."));
    }
}
