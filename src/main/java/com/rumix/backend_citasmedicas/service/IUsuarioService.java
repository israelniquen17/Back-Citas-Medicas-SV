package com.rumix.backend_citasmedicas.service;

import java.util.List;
import java.util.Optional;

import com.rumix.backend_citasmedicas.entidad.Usuario;

public interface IUsuarioService {

    List<Usuario> cargaUsuarios();
    Usuario registrarUsuario(Usuario usuario);
    Optional<Usuario> consultarUsuario(String dni);
    void eliminarUsuario(String dni);
    Optional<Usuario> autenticarUsuario(String correo, String contrasena);
     List<Usuario> buscarPorTipo(String tipoUsuario);
    Optional<Usuario> buscarPorId(Long id);
        boolean existeCorreo(String correo);
    boolean existeNumero(String numero);
    Usuario buscarPorDni(String dni);

    }
