package com.rumix.backend_citasmedicas.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rumix.backend_citasmedicas.entidad.Medico;

public interface IMedicoRepository extends JpaRepository<Medico, Long> {
    Optional<Medico> findByDni(String dni);
    List<Medico> findByEspecialidadNombre(String nombreEspecialidad);
    Optional<Medico> findByCorreoElectronico(String correo);
    Optional<Medico> findByNumeroCelular(String celular);
    List<Medico> findBySedeIdAndActivoTrue(Long sedeId);
    List<Medico> findByEspecialidadId(Long id); 
    List<Medico> findByEspecialidadIdAndSedeId(Long idEspecialidad, Long idSede);   
    List<Medico> findBySedeId(Long sedeId);
    Long countByEspecialidadId(Long especialidadId);


}
