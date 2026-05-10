package com.oct.votazionev3;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/favicon.ico", "/css/**", "/js/**", "/lib/**", "/fonts/**", "/photo/**", "/uploads/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/parlateci-di/**").hasAnyRole("ADMIN", "PARLATECI_DI")
                        .requestMatchers("/parlateci-di-inglese/**").hasAnyRole("ADMIN", "PARLATECI_DI_INGLESE")
                        .requestMatchers("/prova-talento/**").hasAnyRole("ADMIN", "PROVA_TALENTO")
                        .requestMatchers("/corto/**").hasAnyRole("ADMIN", "CORTO_GIURIA")
                        .requestMatchers("/corto-popolare/**","/corto-popolare-finale/**").hasAnyRole("ADMIN", "CORTO_POPOLARE")
                        .requestMatchers("/battle/**","/semi-battle/**","/final-battle/**®").hasAnyRole("ADMIN", "BATTLE_DANZA", "BATTLE_RECITAZIONE", "BATTLE_CANTO", "BATTLE_MUSICA","COMMISSIONE_BATTLE_DANZA","COMMISSIONE_BATTLE_RECITAZIONE","COMMISSIONE_BATTLE_CANTO","COMMISSIONE_BATTLE_MUSICA")
                        .requestMatchers("/login", "/", "/error").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/home", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/")
                );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
