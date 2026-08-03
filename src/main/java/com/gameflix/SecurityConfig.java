package com.gameflix;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Defines which endpoints are public, which require login, and which require ADMIN.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final HtmlAwareEntryPoint entryPoint;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          HtmlAwareEntryPoint entryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.entryPoint = entryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Not needed for a token-based API, and it would block POST /login.
            .csrf(csrf -> csrf.disable())

            // No server session; every request carries its own token.
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/register", "/login").permitAll()
                    // Only the form handlers a signed-out visitor needs are public.
                    // Anything else under /web/ falls through to authenticated().
                    .requestMatchers("/web/login", "/web/register", "/web/logout").permitAll()
                    // Static assets must be reachable before sign-in, or the
                    // login page loads without its stylesheet and fonts.
                    .requestMatchers("/css/**", "/fonts/**").permitAll()
                    // Rejected requests are forwarded to /error; leaving it protected
                    // would turn a real 403 into a misleading 401.
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated())

            // Redirect browsers to /login; return 401 to API clients.
            .exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint))

            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
