package gr.aueb.cf.ttrpgfinder.config;

import gr.aueb.cf.ttrpgfinder.security.SecurityErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, SecurityErrorHandler errorHandler) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .authorizeHttpRequests(auth -> auth
                        // public
                        .requestMatchers(HttpMethod.POST, "/api/users", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/game-systems", "/api/game-groups", "/api/game-groups/*").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**", "/error").permitAll()
                        // by capability
                        .requestMatchers(HttpMethod.POST, "/api/game-systems").hasAuthority("INSERT_GAME_SYSTEM")
                        .requestMatchers(HttpMethod.POST, "/api/game-groups").hasAuthority("INSERT_GROUP")
                        .requestMatchers(HttpMethod.POST, "/api/lfg-posts").hasAuthority("INSERT_LFG_POST")
                        // everything else
                        .anyRequest().authenticated())
                .build();
    }
}
