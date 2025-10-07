package com.rumix.backend_citasmedicas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rumix.backend_citasmedicas.entidad.Usuario;
import com.rumix.backend_citasmedicas.repository.IUsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class UsuarioService implements IUsuarioService {

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Override
    public List<Usuario> cargaUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> consultarUsuario(String dni) {
        return usuarioRepository.findByDni(dni);
    }

    @Override
    @Transactional
    public void eliminarUsuario(String dni) {
        usuarioRepository.deleteByDni(dni);
    }

    @Override
    public Optional<Usuario> autenticarUsuario(String correo, String contrasena) {
        return usuarioRepository.findByCorreoElectronicoAndContrasena(correo, contrasena);
    }

    
    public List<Usuario> buscarPorTipo(String tipo) {
    return usuarioRepository.findByTipoUsuario(tipo);
}

 public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
    
    // UsuarioService.java
    public boolean existeCorreo(String correo) {
    return usuarioRepository.existsByCorreoElectronico(correo);
}
@Override
public boolean existeNumero(String numero) {
    return usuarioRepository.existsByNumeroCelular(numero);
}

@Override
public Usuario buscarPorDni(String dni) {
    return usuarioRepository.findByDni(dni).orElse(null);
}


}
