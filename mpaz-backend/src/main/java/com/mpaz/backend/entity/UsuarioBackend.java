package com.mpaz.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios_backend", uniqueConstraints =
        @UniqueConstraint(name = "uk_usuario_backend_nombre", columnNames = "nombre_usuario"))
public class UsuarioBackend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "nombre_usuario", nullable = false, length = 80)
    private String nombreUsuario;

    @Column(name = "clave_hash", nullable = false, length = 100)
    private String claveHash;

    @Column(nullable = false, length = 20)
    private String rol;

    @Column(length = 10)
    private String curso;

    protected UsuarioBackend() {}

    public UsuarioBackend(String nombre, String nombreUsuario,
                          String claveHash, String rol, String curso) {
        this.nombre = nombre;
        this.nombreUsuario = nombreUsuario;
        this.claveHash = claveHash;
        this.rol = rol;
        this.curso = curso;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getClaveHash() { return claveHash; }
    public String getRol() { return rol; }
    public String getCurso() { return curso; }
}
