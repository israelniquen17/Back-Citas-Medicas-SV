package com.rumix.backend_citasmedicas.Excepciones;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<String> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
    String mensaje = "Error: Ya existe un valor duplicado.";

    Throwable causa = ex.getRootCause();
    if (causa != null && causa.getMessage() != null) {
        String detalle = causa.getMessage();

        if (detalle.contains("dni")) {
            mensaje = "El DNI ya está en uso.";
        } else if (detalle.contains("correo_electronico")) {
            mensaje = "El correo electrónico ya está registrado.";
        } else if (detalle.contains("numero_celular")) {
            mensaje = "El número de celular ya fue registrado.";
        }
    }

    return ResponseEntity.status(HttpStatus.CONFLICT).body(mensaje);
}

    
}
