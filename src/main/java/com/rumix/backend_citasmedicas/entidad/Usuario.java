        package com.rumix.backend_citasmedicas.entidad;

            import jakarta.persistence.*;
            import jakarta.validation.constraints.*;
            import lombok.AllArgsConstructor;
            import lombok.Data;
            import lombok.NoArgsConstructor;

            import java.time.LocalDate;

            @Entity
            @Table(name = "usuarios")
            @Data
            @NoArgsConstructor
            @AllArgsConstructor
            public class Usuario {

                @Id
                @GeneratedValue(strategy = GenerationType.IDENTITY)
                @Column(name = "id_usuario")
                private Long id;
                
                @NotBlank(message = "Complete todos los campos requeridos")
                @Column(nullable = false, unique = true, length = 8)
                private String dni;
                
                @NotBlank(message = "Complete todos los campos requeridos")
                @Column(name = "nombres", nullable = false)
                private String nombres;

                @NotBlank(message = "Complete todos los campos requeridos")
                @Column(name = "apellidos", nullable = false)
                private String apellidos;

                @NotBlank(message = "Complete todos los campos requeridos")
                @Email(message = "Ingrese un correo electrónico válido con el formato nombre@dominio.com")
                @Column(name = "correo_electronico", unique = true, nullable = false)
                private String correoElectronico;

                @NotBlank(message = "Complete todos los campos requeridos")
                @Pattern(regexp = "^9\\d{8}$", message = "Ingrese un número válido de 9 dígitos")
                @Column(name = "numero_celular", nullable = false)
                private String numeroCelular;

                @NotNull(message = "Complete todos los campos requeridos")
                @Column(name = "fecha_nacimiento", nullable = false)
                private LocalDate fechaNacimiento;

                @NotNull(message = "Complete todos los campos requeridos")

                @Column(name = "sexo", nullable = false)
                private String sexo;

                @NotBlank(message = "Complete todos los campos requeridos")
                @Pattern(
                    regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
                    message = "La contraseña debe tener mínimo 8 caracteres, una mayúscula, un número y un símbolo"
                )
                @Column(name = "contrasena", nullable = false)
                private String contrasena;

                @NotNull(message = "Complete todos los campos requeridos")
                @Column(name = "tipo_usuario", nullable = false)
                private String tipoUsuario;
                
                @Column(nullable = false)
                private boolean activo;

                public Usuario(String dni) {
                    this.dni = dni;
                }

            }

            