package br.edu.upe.passa.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /** Conteúdo da prova: todo logado lê, só ADMIN escreve. */
    private static final String[] CONTEUDO = {
            "/api/areas", "/api/areas/**",
            "/api/disciplinas", "/api/disciplinas/**",
            "/api/topicos", "/api/topicos/**",
            "/api/provas", "/api/provas/**",
            "/api/questoes", "/api/questoes/**",
            "/api/alternativas", "/api/alternativas/**"
    };

    private final JwtService jwtService;
    private final SecurityErrorHandler erroHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a

                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login",
                                "/api/usuarios",
                                "/api/usuarios/confirmar-email").permitAll()

                        .requestMatchers("/api/tokens/**").authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/usuarios").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, CONTEUDO).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, CONTEUDO).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, CONTEUDO).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, CONTEUDO).hasRole("ADMIN")

                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(erroHandler)
                        .accessDeniedHandler(erroHandler))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("Login é feito por /api/auth/login");
        };
    }
}