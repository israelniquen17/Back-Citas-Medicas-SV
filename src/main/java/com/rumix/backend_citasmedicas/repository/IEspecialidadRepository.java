package com.rumix.backend_citasmedicas.repository;



import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rumix.backend_citasmedicas.entidad.Especialidad;

public interface IEspecialidadRepository extends JpaRepository<Especialidad, Long> {
    Optional<Especialidad> findByNombre(String nombre);
        boolean existsByNombre(String nombre);


}
