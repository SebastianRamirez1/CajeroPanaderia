package com.panaderia.cajero.security;

import com.panaderia.cajero.config.AppProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final AppProperties appProperties;

    public SecurityConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/css/**", "/js/**", "/login", "/actuator/health").permitAll();
                    if (appProperties.isDatabaseConsoleEnabled()) {
                        auth.requestMatchers("/h2-console/**", "/base-datos").permitAll();
                    }
                    auth.requestMatchers("/productos").hasAnyRole("ADMIN", "SUPERVISOR");
                    auth.requestMatchers("/reportes").hasAnyRole("ADMIN", "SUPERVISOR");
                    auth.requestMatchers("/caja/**", "/turnos/**").hasAnyRole("ADMIN", "CAJERO", "SUPERVISOR");
                    auth.anyRequest().authenticated();
                })
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(Customizer.withDefaults());

        if (appProperties.isDatabaseConsoleEnabled()) {
            http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                    .headers(headers -> headers.frameOptions(frame -> frame.disable()));
        }

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
