package es.nebrija.vulnfollowup.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Control de acceso RBAC para el módulo SGE de proveedores TIC.
 */
@Configuration
@EnableMethodSecurity
public class RbacSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.httpBasic(basic -> {});
        http.authorizeHttpRequests(rules -> {
            rules.requestMatchers(HttpMethod.POST, "/api/providers/**").hasRole("ADMIN");
            rules.requestMatchers(HttpMethod.PUT, "/api/providers/**").hasRole("ADMIN");
            rules.requestMatchers(HttpMethod.GET, "/api/providers/**").authenticated();
            rules.anyRequest().authenticated();
        });
        return http.build();
    }
}
