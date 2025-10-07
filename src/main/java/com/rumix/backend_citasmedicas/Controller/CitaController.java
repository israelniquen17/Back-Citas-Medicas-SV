package com.rumix.backend_citasmedicas.Controller;

import com.rumix.backend_citasmedicas.dto.CitaDTO;
import com.rumix.backend_citasmedicas.dto.CitaTablaDTO;
import com.rumix.backend_citasmedicas.dto.EspecialidadReporteDTO;
import com.rumix.backend_citasmedicas.dto.ReporteSemanalDTO;
import com.rumix.backend_citasmedicas.entidad.Cita;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.service.ICitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:4200")
public class CitaController {

    @Autowired
    private ICitaService citaService;

        @Autowired
    private ICitaRepository citaRepository;

@PostMapping
public ResponseEntity<?> registrarCita(@RequestBody CitaDTO citaDTO) {
    try {
        LocalDate fecha = citaDTO.getFecha();
        LocalTime horario = citaDTO.getHorario();

        // 1. Validar si el usuario ya tiene una cita ese día en la misma especialidad
        boolean yaTieneCitaMismaEspecialidad = citaRepository.existsByUsuarioDniAndFechaAndEspecialidadIdAndEstadoIn(
            citaDTO.getDni(),
            fecha,
            citaDTO.getIdEspecialidad(),
            List.of(Cita.EstadoCita.proxima, Cita.EstadoCita.reprogramada)
        );

        if (yaTieneCitaMismaEspecialidad) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya tienes una cita registrada en esta especialidad para esta fecha.");
        }

        // 2. Validar si el usuario tiene una cita en el mismo horario (comparando hora y minutos)
        boolean usuarioOcupado = citaRepository.usuarioTieneCitaActiva(
            citaDTO.getDni(),
            fecha,
            horario.getHour(),
            horario.getMinute()
        );

        if (usuarioOcupado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya tienes una cita registrada en ese horario.");
        }

        // 3. Solo si el usuario está libre, validar si el médico tiene una cita en ese horario
        boolean medicoOcupado = citaRepository.medicoTieneCitaActivaPorObjeto(
            citaDTO.getIdMedico(),
            fecha,
            horario
        );

        if (medicoOcupado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El médico ya tiene una cita en ese horario.");
        }

        // 4. Registrar la cita
        Cita cita = citaService.convertirYGuardar(citaDTO);
        return ResponseEntity.ok(cita);

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al registrar la cita: " + e.getMessage());
    }
}



    @GetMapping
    public List<Cita> listarCitas() {
        return citaService.listar();
    }
    
    @GetMapping("/usuario/{dni}")
public List<Cita> listarPorDni(@PathVariable String dni) {
    return citaService.listarPorDni(dni);
}
@GetMapping("/tabla")
public ResponseEntity<List<CitaTablaDTO>> obtenerCitasParaTabla() {
    return ResponseEntity.ok(citaService.listarCitasTabla());
}

@GetMapping("/buscar")
public ResponseEntity<?> buscarCitasPorCriterio(
        @RequestParam String criterio,
        @RequestParam(required = false) String estado) {
    try {
        List<CitaTablaDTO> citas = citaService.listarPorNombreODniYEstado(criterio, estado);
        return ResponseEntity.ok(citas);
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}




@GetMapping("/usuario/tabla/{dni}")
public ResponseEntity<List<CitaTablaDTO>> obtenerCitasPorDni(@PathVariable String dni) {
    List<Cita> citas = citaRepository.findByUsuarioDni(dni);

    List<CitaTablaDTO> dtos = citas.stream().map(cita -> new CitaTablaDTO(
    cita.getIdCita(),
    cita.getUsuario().getNombres() + " " + cita.getUsuario().getApellidos(),
    cita.getUsuario().getDni(),
    cita.getFecha().toString(),
    cita.getTurno().name().toLowerCase(),
    cita.getEstado().name().toLowerCase(),
    cita.getMedico().getNombres() + " " + cita.getMedico().getApellidos(),
    cita.getMedico().getEspecialidad().getNombre(),
    cita.getSede().getNombre(),
    cita.getHorario().toString(),
    cita.getMedico().getId() // ✅ Campo faltante
)).collect(Collectors.toList());


    return ResponseEntity.ok(dtos);
}



@PutMapping("/cancelar/{id}")
public ResponseEntity<?> cancelarCita(@PathVariable Long id) {
    try {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada."));

        String dniUsuario = cita.getUsuario().getDni();

        // 1. Verificar que la cita esté en estado 'proxima'
        if (cita.getEstado() != Cita.EstadoCita.proxima) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Solo puedes cancelar citas que estén en estado 'próxima'.");
        }

        // 2. Verificar que falte al menos 1 hora
        LocalDateTime fechaHoraCita = LocalDateTime.of(cita.getFecha(), cita.getHorario());
        LocalDateTime ahora = LocalDateTime.now();

        if (Duration.between(ahora, fechaHoraCita).toMinutes() < 60) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Solo puedes cancelar la cita con al menos 1 hora de anticipación.");
        }

        // 3. Verificar si ya canceló una cita en este mes
        LocalDateTime inicioMes = ahora.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime finMes = inicioMes.plusMonths(1);

        long cancelacionesEsteMes = citaRepository.countByUsuarioDniAndEstadoAndFechaRegistroBetween(
            dniUsuario, Cita.EstadoCita.cancelada, inicioMes, finMes
        );

        if (cancelacionesEsteMes >= 1) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)    
                    .body("Ya has cancelado una cita este mes. Solo se permite una cancelación mensual.");
        }

        // 4. Cancelar la cita
        cita.setEstado(Cita.EstadoCita.cancelada);
        citaRepository.save(cita);

        return ResponseEntity.ok("Cita cancelada correctamente.");
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al cancelar la cita: " + e.getMessage());
    }
}


@PutMapping("/reprogramar/{id}")
public ResponseEntity<?> reprogramarCita(
        @PathVariable Long id,
        @RequestParam String nuevaFecha,
        @RequestParam String nuevoHorario
) {
    try {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada."));

        if (cita.getEstado() != Cita.EstadoCita.proxima) {
            return ResponseEntity.badRequest().body("Solo puedes reprogramar citas próximas.");
        }

        LocalDateTime fechaHoraActual = LocalDateTime.of(cita.getFecha(), cita.getHorario());
        if (Duration.between(LocalDateTime.now(), fechaHoraActual).toMinutes() < 60) {
            return ResponseEntity.badRequest().body("Solo puedes reprogramar con mínimo 1 hora de anticipación.");
        }

        // Validar si ya reprogramó este mes
        LocalDate primerDiaMes = LocalDate.now().withDayOfMonth(1);
        LocalDate ultimoDiaMes = primerDiaMes.withDayOfMonth(primerDiaMes.lengthOfMonth());
        long reprogramadasEsteMes = citaRepository.countByUsuarioAndEstadoAndFechaBetween(
            cita.getUsuario(), Cita.EstadoCita.reprogramada, primerDiaMes, ultimoDiaMes);

        if (reprogramadasEsteMes > 0) {
            return ResponseEntity.badRequest().body("Ya reprogramaste una cita este mes.");
        }

        LocalDate nuevaFechaLocal = LocalDate.parse(nuevaFecha);
        LocalTime nuevoHorarioLocal = LocalTime.parse(nuevoHorario);

        // Verificar si el usuario tiene otra cita en esa fecha y hora
        boolean usuarioOcupado = citaRepository.usuarioTieneCitaActiva(
        cita.getUsuario(), nuevaFechaLocal, nuevoHorarioLocal);

        if (usuarioOcupado) {
            return ResponseEntity.badRequest().body(    "Ya tienes una cita en ese horario.");
        }

        // Verificar si el médico tiene otra cita ese mismo horario
        boolean medicoOcupado = citaRepository.medicoTieneCitaActiva(
        cita.getMedico(), nuevaFechaLocal, nuevoHorarioLocal);

        if (medicoOcupado) {
            return ResponseEntity.badRequest().body("El médico ya tiene una cita en ese horario.");
        }

        // Reprogramar
        cita.setFecha(nuevaFechaLocal);
        cita.setHorario(nuevoHorarioLocal);
        cita.setEstado(Cita.EstadoCita.reprogramada);
        citaRepository.save(cita);

        return ResponseEntity.ok("Cita reprogramada exitosamente.");
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al reprogramar la cita: " + e.getMessage());
    }
}


@GetMapping("/horarios-ocupados/por-turno")
    public ResponseEntity<List<String>> getHorariosOcupados(
            @RequestParam Long idMedico,
            @RequestParam String fecha,
            @RequestParam String turno,
            @RequestParam String dni) {
        List<String> ocupados = citaService.obtenerHorariosOcupadosporturno(idMedico, fecha, turno, dni);
        return ResponseEntity.ok(ocupados);
    }

@GetMapping("/horarios-ocupados")
public List<String> horariosOcupados(
    @RequestParam Long idMedico,
    @RequestParam String fecha,
    @RequestParam String turno
) {
    return citaService.obtenerHorariosOcupados(idMedico, fecha, turno);
}


@GetMapping("/recordatorios/{dni}")
public ResponseEntity<List<CitaTablaDTO>> obtenerCitasProximas(
        @PathVariable String dni,
        @RequestParam(defaultValue = "3") int dias) {
    try {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.plusDays(dias);

        List<Cita> citas = citaRepository.findByUsuarioDniAndFechaBetweenAndEstadoIn(
                dni,
                hoy,
                fechaLimite,
                List.of(Cita.EstadoCita.proxima, Cita.EstadoCita.reprogramada)
        );

        List<CitaTablaDTO> dtos = citas.stream().map(cita -> new CitaTablaDTO(
            cita.getIdCita(),
            cita.getUsuario().getNombres() + " " + cita.getUsuario().getApellidos(),
            cita.getUsuario().getDni(),
            cita.getFecha().toString(),
            cita.getTurno().name().toLowerCase(),
            cita.getEstado().name().toLowerCase(),
            cita.getMedico().getNombres() + " " + cita.getMedico().getApellidos(),
            cita.getMedico().getEspecialidad().getNombre(),
            cita.getSede().getNombre(),
            cita.getHorario().toString(),
            cita.getMedico().getId()
        )).toList();

        return ResponseEntity.ok(dtos);
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(null);
    }
}


@GetMapping("/reporte-semanal")
public ResponseEntity<List<ReporteSemanalDTO>> generarReporteSemanal(
        @RequestParam String inicio,
        @RequestParam String fin,
        @RequestParam(required = false) String dni) {

    LocalDate fechaInicio = LocalDate.parse(inicio);
    LocalDate fechaFin = LocalDate.parse(fin);

    List<ReporteSemanalDTO> reporte;

    if (dni != null && !dni.isEmpty()) {
        reporte = citaRepository.obtenerReporteSemanalPorDni(dni, fechaInicio, fechaFin);
    } else {
        reporte = citaRepository.obtenerReporteSemanal(fechaInicio, fechaFin);
    }

    return ResponseEntity.ok(reporte);
}


@GetMapping("/reporte/especialidades")
public ResponseEntity<List<EspecialidadReporteDTO>> citasPorEspecialidad(
        @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
        @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

    List<Object[]> resultados = citaService.contarCitasPorEspecialidadEntreFechas(inicio, fin);
    List<EspecialidadReporteDTO> response = resultados.stream()
            .map(obj -> new EspecialidadReporteDTO((String) obj[0], (Long) obj[1]))
            .toList();

    return ResponseEntity.ok(response);
}

}
