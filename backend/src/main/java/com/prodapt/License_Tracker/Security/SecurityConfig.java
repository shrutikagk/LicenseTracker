package com.prodapt.License_Tracker.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService,
                          JwtAuthenticationFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // 🔥 ENABLE CORS IN SPRING SECURITY
            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                // 🔥 Allow preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Dashboard
                .requestMatchers(HttpMethod.GET, "/api/dashboard/**").authenticated()

                // Devices
                .requestMatchers(HttpMethod.GET, "/api/devices/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/devices/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.PUT, "/api/devices/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.DELETE, "/api/devices/**").hasAnyRole("ADMIN", "USER")

                // Licenses
                .requestMatchers(HttpMethod.GET, "/api/licenses/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/licenses/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.PUT, "/api/licenses/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.DELETE, "/api/licenses/**").hasAnyRole("ADMIN", "USER")

                // Assignments
             // ✅ Allow read for all authenticated roles
                .requestMatchers(HttpMethod.GET, "/api/assignments/**").authenticated()

                // ✅ Only ADMIN / USER can modify
                .requestMatchers(HttpMethod.POST, "/api/assignments/**").hasAnyRole("ADMIN","USER")
                .requestMatchers(HttpMethod.DELETE, "/api/assignments/**").hasAnyRole("ADMIN","USER")


                // Reports
                .requestMatchers("/api/reports/**").authenticated()

                // Alerts
                .requestMatchers(HttpMethod.GET, "/api/alerts/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/alerts/send-reminder").hasAnyRole("ADMIN", "USER")

                // Audit Logs
                .requestMatchers("/api/audit-logs/**").hasAnyRole("ADMIN", "AUDITOR")

                // User Management
                .requestMatchers("/api/users/**").hasRole("ADMIN")

                    // AI Assistant
                    .requestMatchers("/api/ai/**").authenticated()

                    // Bulk
                .requestMatchers("/api/bulk/**").hasAnyRole("ADMIN", "USER")

                .anyRequest().authenticated()
            )

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            .build();
    }

    // 🔥 THIS IS WHAT ACTUALLY FIXES CORS
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 🔥 CORRECT WAY (supports wildcards)
        config.setAllowedOriginPatterns(List.of("http://localhost:*"));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
