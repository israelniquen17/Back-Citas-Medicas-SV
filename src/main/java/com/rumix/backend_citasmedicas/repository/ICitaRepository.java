package com.rumix.backend_citasmedicas.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rumix.backend_citasmedicas.dto.ReporteSemanalDTO;
import com.rumix.backend_citasmedicas.entidad.Cita;
import com.rumix.backend_citasmedicas.entidad.Cita.EstadoCita;
import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.entidad.Usuario;

public interface ICitaRepository extends JpaRepository<Cita, Long> {
boolean existsByMedico_IdAndFechaAndTurno(Long idMedico, LocalDate fecha, Cita.Turno turno);
List<Cita> findByUsuario(Usuario usuario);
List<Cita> findByUsuarioIn(List<Usuario> usuarios);
@Query("SELECT COUNT(c) FROM Cita c WHERE c.medico.id = :idMedico AND c.fecha = :fecha AND c.turno = :turno AND c.horario = :horario")
long countByMedicoFechaTurnoHorario(
    @Param("idMedico") Long idMedico,
    @Param("fecha") LocalDate fecha,
    @Param("turno") Cita.Turno turno,
    @Param("horario") LocalTime horario
);
List<Cita> findByMedico_IdAndFechaAndTurno(Long idMedico, LocalDate fecha, Cita.Turno turno);


@Query("SELECT COUNT(c) FROM Cita c WHERE c.sede.id = :idSede AND c.estado IN ('proxima', 'reprogramada')")
Long contarCitasPendientesPorSede(@Param("idSede") Long idSede);



@Query("SELECT COUNT(c) FROM Cita c WHERE c.especialidad.id = :idEspecialidad AND c.estado IN ('proxima', 'reprogramada')")
Long contarCitasPendientesPorEspecialidad(@Param("idEspecialidad") Long idEspecialidad);


@Query("SELECT c FROM Cita c WHERE c.medico.id = :idMedico AND c.fecha >= CURRENT_DATE")
    List<Cita> findByMedicoIdAndFechaPosteriorAFechaActual(@Param("idMedico") Long idMedico);

    List<Cita> findByUsuarioDni(String dni);

    long countByUsuarioDniAndEstadoAndFechaRegistroBetween(
    String dni, Cita.EstadoCita estado, LocalDateTime desde, LocalDateTime hasta
);

// Para validar si ya reprogramó en el mes
long countByUsuarioAndEstadoAndFechaBetween(Usuario usuario, Cita.EstadoCita estado, LocalDate desde, LocalDate hasta);

// Verifica si el usuario tiene cita ese día-hora
boolean existsByUsuarioAndFechaAndHorario(Usuario usuario, LocalDate fecha, LocalTime horario);

// Verifica si el médico tiene cita ese día-hora
boolean existsByMedicoAndFechaAndHorario(Medico medico, LocalDate fecha, LocalTime horario);

@Query("SELECT c.horario.toString() FROM Cita c " +
       "WHERE c.fecha = :fecha " +
       "AND (c.usuario.dni = :dni OR c.medico.id = :idMedico) " +
       "AND c.estado IN ('proxima', 'reprogramada')")
List<String> findHorariosOcupados(
    @Param("fecha") LocalDate fecha,
    @Param("dni") String dni,
    @Param("idMedico") Long idMedico
);


@Query("SELECT c.horario FROM Cita c WHERE c.fecha = :fecha AND c.usuario.dni <> :dni AND c.medico.id = :idMedico AND c.turno = :turno AND c.estado = 'proxima'")
List<LocalTime> findHorariosOcupadosConTurno(@Param("fecha") LocalDate fecha,
                                             @Param("dni") String dni,
                                             @Param("idMedico") Long idMedico,
                                             @Param("turno") Cita.Turno turno);


List<Cita> findByMedico_IdAndFechaAndTurnoAndEstadoNot(
    Long idMedico,
    LocalDate fecha,
    Cita.Turno turno,
    Cita.EstadoCita estado
);

@Query("SELECT COUNT(c) > 0 FROM Cita c " +
       "WHERE c.usuario = :usuario AND c.fecha = :fecha AND c.horario = :horario " +
       "AND c.estado IN ('proxima', 'reprogramada')")
boolean usuarioTieneCitaActiva(@Param("usuario") Usuario usuario,
                                @Param("fecha") LocalDate fecha,
                                @Param("horario") LocalTime horario);

@Query("SELECT COUNT(c) > 0 FROM Cita c " +
       "WHERE c.medico = :medico AND c.fecha = :fecha AND c.horario = :horario " +
       "AND c.estado IN ('proxima', 'reprogramada')")
boolean medicoTieneCitaActiva(@Param("medico") Medico medico,
                               @Param("fecha") LocalDate fecha,
                               @Param("horario") LocalTime horario);

boolean existsByUsuarioIdAndEstado(Long usuarioId, EstadoCita estado);

boolean existsByMedicoIdAndEstado(Long medicoId, EstadoCita estado);

List<Cita> findByUsuarioDniAndFecha(String dni, LocalDate fecha);


// 1. Verificar si el usuario ya tiene una cita en esa especialidad y fecha
boolean existsByUsuarioDniAndFechaAndEspecialidadIdAndEstadoIn(
    String dni,
    LocalDate fecha,
    Long idEspecialidad,
    List<Cita.EstadoCita> estados
);


@Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.usuario.dni = :dni AND c.fecha = :fecha AND FUNCTION('HOUR', c.horario) = :hora AND FUNCTION('MINUTE', c.horario) = :minuto AND c.estado IN ('proxima', 'reprogramada')")
boolean usuarioTieneCitaActiva(@Param("dni") String dni, @Param("fecha") LocalDate fecha, @Param("hora") int hora, @Param("minuto") int minuto);


// 3. Verificar si el médico ya tiene cita en ese horario
@Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.medico.id = :idMedico AND c.fecha = :fecha AND c.horario = :horario AND c.estado IN ('proxima', 'reprogramada')")
boolean medicoTieneCitaActivaPorObjeto(
    @Param("idMedico") Long idMedico,
    @Param("fecha") LocalDate fecha,
    @Param("horario") LocalTime horario
);

List<Cita> findByUsuarioDniAndFechaBetweenAndEstadoIn(String dni, LocalDate desde, LocalDate hasta, List<Cita.EstadoCita> estados);


@Query("SELECT new com.rumix.backend_citasmedicas.dto.ReporteSemanalDTO(" +
       "c.fecha, CONCAT(c.usuario.nombres, ' ', c.usuario.apellidos), " +
       "CONCAT(c.medico.nombres, ' ', c.medico.apellidos), " +
       "c.medico.especialidad.nombre, COUNT(c)) " +
       "FROM Cita c " +
       "WHERE c.fecha BETWEEN :inicio AND :fin " +
       "GROUP BY c.fecha, c.usuario.nombres, c.usuario.apellidos, c.medico.nombres, c.medico.apellidos, c.medico.especialidad.nombre " +
       "ORDER BY c.fecha")
List<ReporteSemanalDTO> obtenerReporteSemanal(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);


@Query("SELECT new com.rumix.backend_citasmedicas.dto.ReporteSemanalDTO(" +
        "c.fecha, CONCAT(c.usuario.nombres, ' ', c.usuario.apellidos), " +
        "CONCAT(c.medico.nombres, ' ', c.medico.apellidos), " +
        "c.medico.especialidad.nombre, COUNT(c)) " +
        "FROM Cita c " +
       "WHERE c.usuario.dni = :dni AND c.fecha BETWEEN :inicio AND :fin " +
       "GROUP BY c.fecha, c.medico.nombres, c.medico.apellidos, c.medico.especialidad.nombre")
List<ReporteSemanalDTO> obtenerReporteSemanalPorDni(
        @Param("dni") String dni,
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin);



@Query("SELECT c.especialidad.nombre, COUNT(c) " +
       "FROM Cita c " +
       "WHERE c.fecha BETWEEN :inicio AND :fin " +
       "AND c.estado != 'cancelada' " +  // 👈 importante
       "GROUP BY c.especialidad.nombre")
List<Object[]> contarCitasPorEspecialidadEntreFechas(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

}