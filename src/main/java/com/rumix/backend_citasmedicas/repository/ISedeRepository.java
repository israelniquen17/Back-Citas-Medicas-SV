package com.rumix.backend_citasmedicas.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.rumix.backend_citasmedicas.entidad.Sede;

import java.util.Optional;

public interface ISedeRepository extends JpaRepository<Sede, Long> {
    Optional<Sede> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
}
