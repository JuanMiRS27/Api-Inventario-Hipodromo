package com.example.apiinventario.security.infrastructure.config;

import com.example.apiinventario.security.infrastructure.auth.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, UserDetailsService userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index.html",
                                "/favicon.ico", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/*.js", "/*.css", "/*.woff2", "/*.map", "/*.json")
                                .permitAll()
                        .requestMatchers(HttpMethod.GET, "/ejemplares/**")
                                .permitAll()
                        .requestMatchers("/api/v1/auth/login", "/api/v1/auth/register").permitAll()
                        .requestMatchers("/api/v1/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/products/stock-adjustments").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/horses/**").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/horses/*/purchase").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/horses/registry-movements/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/horses/registry-movements/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/products/*/photo").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/products/**").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/races/**").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/races/*/registrations").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/races/*/start").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/races/*/results").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/races/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/races/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/sales/**").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/sales/mine").hasAnyRole("USER", "OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/sales/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/product-images/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/products/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/products/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/products/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/horses/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/horses/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/horses/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/audit-logs/**").hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/audit-logs/**").hasAnyRole("OPERADOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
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
