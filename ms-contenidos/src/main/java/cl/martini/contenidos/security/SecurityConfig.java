package cl.martini.contenidos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, JwtService jwt) throws Exception {
        http.csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/v1/estado", "/doc/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/contenidos/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/contenidos/*/visitas").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((rq, rs, ex) -> {
                    rs.setStatus(401);
                    rs.setContentType("application/json;charset=UTF-8");
                    rs.getWriter().write("{\"error\":\"Debes iniciar sesión\"}");
                })
                .accessDeniedHandler((rq, rs, ex) -> {
                    rs.setStatus(403);
                    rs.setContentType("application/json;charset=UTF-8");
                    rs.getWriter().write("{\"error\":\"No tienes permiso\"}");
                }))
            .addFilterBefore(new JwtFilter(jwt), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
