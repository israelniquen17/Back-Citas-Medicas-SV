package com.rumix.backend_citasmedicas.service;

import com.rumix.backend_citasmedicas.dto.CitaDTO;
import com.rumix.backend_citasmedicas.dto.CitaTablaDTO;
import com.rumix.backend_citasmedicas.entidad.Cita;
import com.rumix.backend_citasmedicas.entidad.Especialidad;
import com.rumix.backend_citasmedicas.entidad.Medico;
import com.rumix.backend_citasmedicas.entidad.Sede;
import com.rumix.backend_citasmedicas.entidad.Usuario;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ICitaServiceImpl implements ICitaService {

    @Autowired
    private ICitaRepository repository;

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Override
    public Cita guardar(Cita cita) {
        boolean existe = repository.existsByMedico_IdAndFechaAndTurno(
            cita.getMedico().getId(), cita.getFecha(), cita.getTurno()
        );

        if (existe) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este médico ya tiene una cita en esa fecha y turno.");
        }

        return repository.save(cita);
    }

    @Override
    public List<Cita> listar() {
        return repository.findAll();
    }

    @Override
public Cita convertirYGuardar(CitaDTO dto) {
    Usuario usuario = usuarioService.buscarPorDni(dto.getDni());
    if (usuario == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario con ese DNI no encontrado");
    }

    Cita.Turno turnoEnum;
    try {
        turnoEnum = Cita.Turno.valueOf(dto.getTurno());
    } catch (IllegalArgumentException e) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Turno inválido: " + dto.getTurno());
    }

    // ✅ Validar si el usuario ya tiene una cita en la misma fecha y hora
    boolean yaTieneCita = repository.existsByUsuarioAndFechaAndHorario(usuario, dto.getFecha(), dto.getHorario());
    if (yaTieneCita) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tienes una cita registrada en esta fecha y horario.");
    }

    // Validar si el médico ya tiene 4 citas en ese turno-horario
    long cantidad = repository.countByMedicoFechaTurnoHorario(
        dto.getIdMedico(),
        dto.getFecha(),
        turnoEnum,
        dto.getHorario()
    );

    if (cantidad >= 4) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Este médico ya tiene el máximo de citas para ese horario.");
    }

    Cita cita = new Cita();
    cita.setUsuario(usuario);
    cita.setMedico(new Medico(dto.getIdMedico()));
    cita.setSede(new Sede(dto.getIdSede()));
    cita.setEspecialidad(new Especialidad(dto.getIdEspecialidad()));
    cita.setFecha(dto.getFecha());
    cita.setTurno(turnoEnum);
    cita.setHorario(dto.getHorario());
    cita.setEstado(Cita.EstadoCita.proxima);

    return repository.save(cita);
}


    @Override
    public List<Cita> listarPorDni(String dni) {
        Usuario usuario = usuarioService.buscarPorDni(dni);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        return repository.findByUsuario(usuario);
    }

    @Override
    public List<CitaTablaDTO> listarCitasTabla() {
            actualizarCitasFinalizadas(); 

        return repository.findAll().stream().map(cita -> new CitaTablaDTO(
            cita.getIdCita(),
            cita.getUsuario().getNombres() + " " + cita.getUsuario().getApellidos(),
            cita.getUsuario().getDni(),
            cita.getFecha().toString(),
            cita.getTurno().name().toLowerCase(),
            cita.getEstado().name().toLowerCase(),
            cita.getMedico().getNombres() + " " + cita.getMedico().getApellidos(),
            cita.getEspecialidad().getNombre(),
            cita.getSede().getNombre(),
            cita.getHorario().toString(),
            cita.getMedico().getId()
        )).collect(Collectors.toList());
    }

    @Override
    public List<CitaTablaDTO> listarPorNombreODniYEstado(String criterio, String estado) {
        List<Usuario> usuarios = usuarioRepository.findByDniContainingIgnoreCaseOrNombresContainingIgnoreCase(criterio, criterio);

        if (usuarios.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }

        List<Cita> citas = repository.findByUsuarioIn(usuarios);

        if (estado != null && !estado.isBlank()) {
            citas = citas.stream()
                         .filter(c -> c.getEstado().name().equalsIgnoreCase(estado))
                         .toList();
        }

        if (citas.isEmpty()) {
            throw new RuntimeException("Este usuario no tiene citas registradas");
        }

        return citas.stream().map(c -> new CitaTablaDTO(
            c.getIdCita(),
            c.getUsuario().getNombres() + " " + c.getUsuario().getApellidos(),
            c.getUsuario().getDni(),
            c.getFecha().toString(),
            c.getTurno().name().toLowerCase(),
            c.getEstado().name().toLowerCase(),
            c.getMedico().getNombres() + " " + c.getMedico().getApellidos(),
            c.getEspecialidad().getNombre(),
            c.getSede().getNombre(),
            c.getHorario().toString(),
            c.getMedico().getId()
        )).toList();
    }


   @Override
    public List<String> obtenerHorariosOcupadosporturno(Long idMedico, String fecha, String turno, String dni) {
        Cita.Turno turnoEnum;
        try {
            turnoEnum = Cita.Turno.valueOf(capitalize(turno));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Turno inválido: " + turno);
        }

        List<LocalTime> horariosLocalTime = repository.findHorariosOcupadosConTurno(
            LocalDate.parse(fecha),
            dni,
            idMedico,
            turnoEnum
        );

        return horariosLocalTime.stream()
                .map(LocalTime::toString)
                .collect(Collectors.toList());
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0,1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @Override
public List<String> obtenerHorariosOcupados(Long idMedico, String fechaStr, String turno) {
    LocalDate fecha = LocalDate.parse(fechaStr);

    Cita.Turno turnoEnum;
    try {
        turnoEnum = Cita.Turno.valueOf(capitalize(turno));
    } catch (IllegalArgumentException e) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Turno inválido: " + turno);
    }

    List<Cita> citas = repository.findByMedico_IdAndFechaAndTurnoAndEstadoNot(
        idMedico,
        fecha,
        turnoEnum,
        Cita.EstadoCita.cancelada
    );

    return citas.stream()
            .map(c -> c.getHorario().toString().substring(0, 5)) // formato HH:mm
            .collect(Collectors.toList());
}

@Override
public void actualizarCitasFinalizadas() {
    List<Cita> citasPendientes = repository.findAll().stream()
        .filter(c -> (c.getEstado() == Cita.EstadoCita.proxima || c.getEstado() == Cita.EstadoCita.reprogramada))
        .collect(Collectors.toList());

    LocalDate hoy = LocalDate.now();
    LocalTime ahora = LocalTime.now();

    for (Cita cita : citasPendientes) {
        boolean yaPaso = cita.getFecha().isBefore(hoy) ||
                         (cita.getFecha().isEqual(hoy) && cita.getHorario().isBefore(ahora));
        if (yaPaso) {
            cita.setEstado(Cita.EstadoCita.finalizada);
            repository.save(cita);
        }
    }
}
@Override
public List<Object[]> contarCitasPorEspecialidadEntreFechas(LocalDate inicio, LocalDate fin) {
    return repository.contarCitasPorEspecialidadEntreFechas(inicio, fin);
}

}

