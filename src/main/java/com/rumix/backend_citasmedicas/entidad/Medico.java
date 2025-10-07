package com.rumix.backend_citasmedicas.entidad;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "medicos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medico")
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String nombres;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String apellidos;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}$")
    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @NotBlank
    @Email
    @Column(name = "correo_electronico", nullable = false, unique = true)
    private String correoElectronico;

    @NotBlank
    @Pattern(regexp = "^9[0-9]{8}$")
    @Column(name = "numero_celular", nullable = false)
    private String numeroCelular;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String sexo;

    @NotNull
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @ElementCollection(targetClass = Turno.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "medico_turnos", joinColumns = @JoinColumn(name = "id_medico"))
    @Column(name = "turno")
    private Set<Turno> horariosAtencion;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_especialidad", nullable = true)
    @NotNull(message = "Se requiere especialidad")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // Evita problemas al serializar
    private Especialidad especialidad;

    @Column(nullable = true)
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sede", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
private Sede sede;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
        fechaActualizacion = fechaRegistro;
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
    public Medico(Long id) {
    this.id = id;
}


}
