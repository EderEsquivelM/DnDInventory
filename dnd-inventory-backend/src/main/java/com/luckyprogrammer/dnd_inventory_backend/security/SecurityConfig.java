package com.luckyprogrammer.dnd_inventory_backend.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final HandlerExceptionResolver exceptionResolver;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.exceptionResolver = exceptionResolver;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                exceptionResolver.resolveException(request, response, null, authException))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                exceptionResolver.resolveException(request, response, null, accessDeniedException)))
                .authorizeHttpRequests(auth -> auth
                        // 1. Login público
                        .requestMatchers(HttpMethod.POST, "/dnd/v1/auth/login").permitAll()

                        // 2. Consultas admin del catálogo (siempre ANTES de las rutas públicas /*)
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/items/admin", "/dnd/v1/items/admin/**")
                                .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/categories/admin", "/dnd/v1/categories/admin/**")
                                .hasAnyRole("USER", "ADMIN")

                        // 3. Lectura pública del catálogo
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/items", "/dnd/v1/items/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/categories", "/dnd/v1/categories/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/item-classes", "/dnd/v1/item-classes/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/dnd/v1/damage-types", "/dnd/v1/damage-types/**").permitAll()

                        // 4. Gestión de catálogo (USER = admin catálogo, ADMIN = admin general)
                        .requestMatchers(HttpMethod.POST, "/dnd/v1/items", "/dnd/v1/categories")
                                .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/dnd/v1/items/**", "/dnd/v1/categories/**")
                                .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/dnd/v1/items/**", "/dnd/v1/categories/**")
                                .hasAnyRole("ADMIN")

                        // 5. Perfil propio (cualquier usuario autenticado)
                        .requestMatchers("/dnd/v1/users/me", "/dnd/v1/users/me/**")
                                .hasAnyRole("USER", "ADMIN")

                        // 6. Administración general y auditoría (solo ADMIN)
                        .requestMatchers("/dnd/v1/users", "/dnd/v1/users/**").hasRole("ADMIN")
                        .requestMatchers("/dnd/v1/audit-logs", "/dnd/v1/audit-logs/**").hasRole("ADMIN")
                        
                        .requestMatchers(
                                        "/v3/api-docs/**",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html").permitAll()
                                        
                        // 7. Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}