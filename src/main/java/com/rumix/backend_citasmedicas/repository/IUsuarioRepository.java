package com.rumix.backend_citasmedicas.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rumix.backend_citasmedicas.entidad.Usuario;

public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByDni(String dni);
    void deleteByDni(String dni);
    Optional<Usuario> findByCorreoElectronicoAndContrasena(String correo, String contrasena);
    List<Usuario> findByTipoUsuario(String tipoUsuario);
    Usuario findByCorreoElectronico(String correoElectronico);
    boolean existsByCorreoElectronico(String correoElectronico);
    boolean existsByNumeroCelular(String numeroCelular);
    Usuario findByNumeroCelular(String numeroCelular);
    List<Usuario> findByActivoTrue();
    List<Usuario> findByDniContainingIgnoreCaseOrNombresContainingIgnoreCase(String dni, String nombres);
    // IUsuarioRepository.java
    // IUsuarioRepository.java o IPersonaRepository.java




}
