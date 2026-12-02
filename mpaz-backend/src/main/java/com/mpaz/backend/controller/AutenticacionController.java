package com.mpaz.backend.controller;

import com.mpaz.backend.entity.UsuarioBackend;
import com.mpaz.backend.repository.UsuarioBackendRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {
    private final AuthenticationManager autenticador;
    private final UsuarioBackendRepository usuarios;
    private final JwtEncoder encoderJwt;
    private final PasswordEncoder encoderClave;

    public AutenticacionController(AuthenticationManager autenticador,
                                  UsuarioBackendRepository usuarios,
                                  JwtEncoder encoderJwt,
                                  PasswordEncoder encoderClave) {
        this.autenticador = autenticador;
        this.usuarios = usuarios;
        this.encoderJwt = encoderJwt;
        this.encoderClave = encoderClave;
    }

    public record SolicitudLogin(String nombreUsuario, String clave) {}
    public record RespuestaLogin(String token, Long id, String nombre,
                                String nombreUsuario, String rol, String curso) {}
    public record SolicitudUsuario(String nombre, String nombreUsuario,
                                  String clave, String rol, String curso) {}
    public record UsuarioVisible(Long id, String nombre, String nombreUsuario,
                                 String rol, String curso) {}

    @PostMapping("/login")
    public RespuestaLogin login(@RequestBody SolicitudLogin datos) {
        if (datos == null || datos.nombreUsuario() == null || datos.clave() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa las credenciales");
        }
        try {
            autenticador.authenticate(new UsernamePasswordAuthenticationToken(
                    datos.nombreUsuario().trim(), datos.clave()));
        } catch (BadCredentialsException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Usuario o clave incorrectos");
        }

        UsuarioBackend usuario = usuarios.findByNombreUsuario(datos.nombreUsuario().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mpaz-pro")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofHours(4)))
                .subject(usuario.getNombreUsuario())
                .claim("rol", usuario.getRol())
                .claim("uid", usuario.getId().toString())
                .claim("curso", usuario.getCurso() == null ? "" : usuario.getCurso())
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoderJwt.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
        return new RespuestaLogin(token, usuario.getId(), usuario.getNombre(),
                usuario.getNombreUsuario(), usuario.getRol(), usuario.getCurso());
    }

    @PostMapping("/usuarios")
    @PreAuthorize("hasRole('UTP')")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioVisible crearUsuario(@RequestBody SolicitudUsuario datos) {
        if (datos == null || datos.nombre() == null || datos.nombre().isBlank()
                || datos.nombreUsuario() == null || datos.nombreUsuario().isBlank()
                || datos.clave() == null || datos.clave().length() < 8
                || datos.rol() == null
                || !Set.of("ESTUDIANTE", "DOCENTE", "UTP").contains(datos.rol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Datos invalidos o clave de menos de 8 caracteres");
        }
        String username = datos.nombreUsuario().trim();
        if (usuarios.existsByNombreUsuario(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuario ya existe");
        }
        String curso = "ESTUDIANTE".equals(datos.rol()) ? datos.curso() : null;
        if ("ESTUDIANTE".equals(datos.rol()) &&
                (curso == null || !Set.of("1A", "1B").contains(curso))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Curso debe ser 1A o 1B");
        }
        UsuarioBackend creado = usuarios.save(new UsuarioBackend(
                datos.nombre().trim(), username, encoderClave.encode(datos.clave()),
                datos.rol(), curso));
        return new UsuarioVisible(creado.getId(), creado.getNombre(),
                creado.getNombreUsuario(), creado.getRol(), creado.getCurso());
    }
}
