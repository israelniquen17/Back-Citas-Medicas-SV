package com.rumix.backend_citasmedicas.Controller;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rumix.backend_citasmedicas.entidad.Cita.EstadoCita;
import com.rumix.backend_citasmedicas.entidad.Usuario;
import com.rumix.backend_citasmedicas.repository.ICitaRepository;
import com.rumix.backend_citasmedicas.repository.IUsuarioRepository;
import com.rumix.backend_citasmedicas.service.IUsuarioService;


@CrossOrigin(origins = {"http://localhost:4200"})
@RestController
@RequestMapping("/api/")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IUsuarioRepository usuarioRepository;
    

    @GetMapping("/usuarios")
    public List<Usuario> lista() {
        return usuarioService.cargaUsuarios();

    }
    @PostMapping("/usuario")
public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
    if (usuarioService.consultarUsuario(usuario.getDni()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El DNI ya está en uso.");
    }
    if (usuarioService.existeCorreo(usuario.getCorreoElectronico())) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El correo electrónico ya está registrado.");
    }
    if (usuarioService.existeNumero(usuario.getNumeroCelular())) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El número de celular ya fue registrado.");
    }

    // ✅ Validación de contraseña
    String password = usuario.getContrasena();
    if (password.length() < 8 ||
        !password.matches(".*[A-Z].*") ||
        !password.matches(".*[0-9].*") ||
        !password.matches(".*[@#$%^&+_=!].*")) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("La contraseña debe tener mínimo 8 caracteres, una mayúscula, un número y un símbolo(@#$).");
    }

    Usuario nuevo = usuarioService.registrarUsuario(usuario);
    return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
}


    @PutMapping("/usuario/{dni}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable String dni, @RequestBody Usuario usuario) {
        Optional<Usuario> usuarioBusca = usuarioService.consultarUsuario(dni);
        if (usuarioBusca.isPresent()) {
            Usuario user = usuarioBusca.get();
            user.setNombres(usuario.getNombres());
            user.setApellidos(usuario.getApellidos());
            user.setCorreoElectronico(usuario.getCorreoElectronico());
            user.setNumeroCelular(usuario.getNumeroCelular());
            user.setFechaNacimiento(usuario.getFechaNacimiento());
            user.setSexo(usuario.getSexo());
            user.setContrasena(usuario.getContrasena());
            user.setTipoUsuario(usuario.getTipoUsuario());
            return ResponseEntity.ok(usuarioService.registrarUsuario(user));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/usuario/{dni}")
    public ResponseEntity<?> eliminar(@PathVariable String dni) {
        Optional<Usuario> usuarioBusca = usuarioService.consultarUsuario(dni);
        if (usuarioBusca.isPresent()) {
            usuarioService.eliminarUsuario(dni);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody Usuario usuario) {
    // Paso 1: buscar solo por correo
    Usuario encontrado = usuarioRepository.findByCorreoElectronico(usuario.getCorreoElectronico());

    // Paso 2: verificar si existe
    if (encontrado == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body("Correo o contraseña incorrectos");
    }

    // Paso 3: verificar si la contraseña coincide
    if (!encontrado.getContrasena().equals(usuario.getContrasena())) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body("Correo o contraseña incorrectos");
    }

    // Paso 4: verificar si está activo
    if (!encontrado.isActivo()) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                             .body("Usuario inactivo. Comuníquese con el administrador.");
    }

    // Todo bien
    return ResponseEntity.ok(encontrado);
}


    @GetMapping("/usuario/{dni}")
    public ResponseEntity<Usuario> obtenerUsuario(@PathVariable String dni) {
        Optional<Usuario> usuario = usuarioService.consultarUsuario(dni);
        return usuario.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/buscar-por-tipo/{tipo}")
        public ResponseEntity<List<Usuario>> buscarPorTipoUsuario(@PathVariable String tipo) {
            List<Usuario> usuarios = usuarioService.buscarPorTipo(tipo);
                if (usuarios.isEmpty()) {
                return ResponseEntity.noContent().build();
                }
                    return ResponseEntity.ok(usuarios);
                    }
    
@PostMapping("/usuario/cambiar-contrasena")
public ResponseEntity<?> cambiarContrasena(@RequestBody Map<String, String> datos) {
    String dni = datos.get("dni"); // realmente es el DNI
    String contrasenaActual = datos.get("actual");
    String nuevaContrasena = datos.get("nueva");

    System.out.println("DNI recibido: " + dni);
    System.out.println("Contraseña actual: " + contrasenaActual);
    System.out.println("Nueva contraseña: " + nuevaContrasena);

    if (dni == null || contrasenaActual == null || nuevaContrasena == null) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", "Datos incompletos"));
    }

    Optional<Usuario> usuarioOpt = usuarioService.consultarUsuario(dni);

    if (usuarioOpt.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Usuario no encontrado"));
    }

    Usuario usuario = usuarioOpt.get();

    if (!usuario.getContrasena().equals(contrasenaActual)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", "Contraseña actual incorrecta"));
    }

    usuario.setContrasena(nuevaContrasena);
    usuarioService.registrarUsuario(usuario);

    return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada exitosamente"));
}

        
    @GetMapping("/correo-existe")
public boolean correoExiste(@RequestParam String correo, @RequestParam(required = false) String dni) {
    Usuario usuarioExistente = usuarioRepository.findByCorreoElectronico(correo);
    if (usuarioExistente == null) return false;
    return dni == null || !usuarioExistente.getDni().equals(dni);
}

@GetMapping("/numero-existe")
public boolean numeroExiste(@RequestParam String numero, @RequestParam(required = false) String dni) {
    Usuario usuarioExistente = usuarioRepository.findByNumeroCelular(numero);
    if (usuarioExistente == null) return false;
    return dni == null || !usuarioExistente.getDni().equals(dni);
}


@Autowired
private ICitaRepository citaRepository;

@PutMapping("/usuarios/{id}/baja")
public ResponseEntity<?> darDeBaja(@PathVariable Long id) {
    Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
    if (usuarioOpt.isPresent()) {
        Usuario usuario = usuarioOpt.get();

        boolean tieneCitasActivas = citaRepository.existsByUsuarioIdAndEstado(id, EstadoCita.proxima);

        if (tieneCitasActivas) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("No se puede dar de baja al usuario porque tiene citas activas.");
        }

        usuario.setActivo(false);
        usuarioRepository.save(usuario);
        return ResponseEntity.ok().build();
    }
    return ResponseEntity.notFound().build();
}


@GetMapping("/usuarios/activos")
public List<Usuario> listarActivos() {
    return usuarioRepository.findByActivoTrue();
}


}