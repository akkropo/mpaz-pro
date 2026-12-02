package com.mpaz.backend.security;

import com.mpaz.backend.repository.UsuarioBackendRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioBackendRepository usuarios) {
        return nombreUsuario -> {
            var usuario = usuarios.findByNombreUsuario(nombreUsuario)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario inexistente"));
            return User.withUsername(usuario.getNombreUsuario())
                    .password(usuario.getClaveHash())
                    .authorities("ROLE_" + usuario.getRol())
                    .build();
        };
    }

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService detalles, PasswordEncoder encoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(detalles);
        proveedor.setPasswordEncoder(encoder);
        return new ProviderManager(proveedor);
    }

    @Bean
    SecretKey claveJwt(@Value("${MPAZ_JWT_SECRET:}") String secretoBase64) {
        if (secretoBase64.isBlank()) {
            throw new IllegalStateException("Configura MPAZ_JWT_SECRET con 32 bytes en Base64");
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(secretoBase64);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("MPAZ_JWT_SECRET no es Base64 valido", ex);
        }
        if (bytes.length < 32) {
            throw new IllegalStateException("MPAZ_JWT_SECRET requiere al menos 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey claveJwt) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(claveJwt)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("mpaz-pro"));
        return decoder;
    }

    @Bean
    SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("rol");
        autoridades.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/error", "/api/estado", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/usuarios").hasRole("UTP")
                        .requestMatchers(HttpMethod.GET, "/api/informes/estudiantes")
                        .hasAnyRole("DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.GET, "/api/materiales/publicados")
                        .hasAnyRole("ESTUDIANTE", "DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.GET, "/api/materiales/pendientes").hasRole("UTP")
                        .requestMatchers(HttpMethod.GET, "/api/materiales/**")
                        .hasAnyRole("DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.POST, "/api/materiales")
                        .hasAnyRole("DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.PUT, "/api/materiales/*/enviar-revision")
                        .hasAnyRole("DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.PUT, "/api/materiales/*/autorizar").hasRole("UTP")
                        .requestMatchers(HttpMethod.PUT, "/api/materiales/*/publicar").hasRole("UTP")
                        .requestMatchers(HttpMethod.POST, "/api/resultados").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/resultados/curso/**")
                        .hasAnyRole("DOCENTE", "UTP")
                        .requestMatchers(HttpMethod.GET, "/api/resultados/estudiante/**")
                        .hasAnyRole("DOCENTE", "UTP")
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(convertidor)));
        return http.build();
    }
}
