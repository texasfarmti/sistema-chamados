package com.bitrx.sistemachamados.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bitrx.sistemachamados.security.LoginFailureHandler;
import com.bitrx.sistemachamados.security.LoginSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private LoginSuccessHandler loginSuccessHandler;

    @Autowired
        private LoginFailureHandler failureHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/images/**", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/push/subscribe").permitAll()
                        .requestMatchers("/2fa/**").authenticated()

                        .requestMatchers("/selecionar-modulo").authenticated()

                        .requestMatchers("/chamados/**").hasAuthority("MODULO_CHAMADOS")
                        .requestMatchers("/video/**").hasAuthority("MODULO_ECOMMERCE")
                        .requestMatchers("/videos/**").hasAuthority("MODULO_ECOMMERCE")
                        .requestMatchers("/api/videos/**").hasAuthority("MODULO_ECOMMERCE")
                        .requestMatchers("/analise-dados/**").hasAuthority("MODULO_ANALISE_DADOS")
                        .requestMatchers("/separacao/**").hasAuthority("MODULO_SEPARACAO")
                        .requestMatchers("/ajudantes-temporarios/**")
                                .hasAuthority("PERMISSAO_GERENCIAR_AJUDANTES_TEMPORARIOS")
                        .requestMatchers("/embaladores/**")
                                .hasAuthority("PERMISSAO_GERENCIAR_EMBALADORES")
                        .requestMatchers("/embalamento-pedido/**").hasAuthority("MODULO_EMBALAMENTO")

                        .requestMatchers("/usuarios/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/push/subscribe",
                                "/api/upload"
                        )
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(loginSuccessHandler)
                        .failureHandler(failureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                )
                .sessionManagement(session -> session
                .invalidSessionUrl("/login?expired")
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .and()
                .sessionFixation().migrateSession()
                )
                .headers(headers -> headers
                .cacheControl(cache -> {})
                .contentSecurityPolicy(csp -> csp
                .policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline' blob: https://cdn.jsdelivr.net; " +
                        "connect-src 'self' https://typebot.io https://viewer.typebot.io; " +
                        "frame-src 'self' https://typebot.io https://viewer.typebot.io; " +
                        "worker-src 'self' blob:; " +
                        "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net; " +
                        "img-src 'self' data: blob:; " +
                        "font-src 'self' https://cdn.jsdelivr.net;"
                        )
                )
                .frameOptions(frame -> frame.sameOrigin())
                .httpStrictTransportSecurity(hsts -> hsts
                        .includeSubDomains(true)
                        .maxAgeInSeconds(31536000)
                        )
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
