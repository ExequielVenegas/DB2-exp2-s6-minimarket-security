package com.minimarket.security.config;

import com.minimarket.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Acceso público
                        .requestMatchers("/public/**").permitAll()

                        // Solo ADMIN puede crear, modificar o eliminar productos
                        .requestMatchers(HttpMethod.POST,   "/api/productos/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/productos/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAuthority("ADMIN")

                        // Solo ADMIN puede registrar o modificar movimientos de inventario
                        .requestMatchers(HttpMethod.POST,   "/api/inventario/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/inventario/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/inventario/**").hasAuthority("ADMIN")

                        // Solo CAJERO puede crear ventas
                        .requestMatchers(HttpMethod.POST, "/api/ventas/**").hasAuthority("CAJERO")

                        // Cualquier otro endpoint requiere autenticación
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/public/hola", true)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/public/hola")
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Configuración de encriptación de contraseñas
    }
}
