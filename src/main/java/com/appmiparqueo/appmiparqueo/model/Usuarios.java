package com.appmiparqueo.appmiparqueo.model;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Usuarios {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id_usuario;

    @NotBlank
    @Size(max = 80)
    @Column(name = "nombres", nullable = false, length = 80)
    private String nombre;

    @NotBlank
    @Size(max = 80)
    @Column(name = "apellidos", nullable = false, length = 80)
    private String apellido;

    @NotBlank
    @Email
    @Size(max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    @NotBlank
    @Size(max = 15)
    @Column(nullable = false, length = 15)
    private String telefono;

    @Column(name = "contrasena_hash", nullable = false)
    @JsonIgnore
    private String contrasenaHash;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(nullable = false)
    private String estado = "activo";

    @Transient
    private String usuario;

    @Transient
    private Long rol;

    @Transient
    private String contrasena;

    @Transient
    private Integer puntos = 0;

    @Transient
    private Integer visitas = 0;

    @Transient
    private long vehiculosRegistrados;

    @Transient
    private long reservasRegistradas;
}
