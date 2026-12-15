package com.example.demo.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @org.springframework.core.annotation.Order(1)
    SecurityFilterChain enrollmentApi(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/enrollments")
                .sessionManagement(s -> s.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/enrollments"))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(org.springframework.security.config.Customizer.withDefaults())
                .build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${app.remember-key}") String rememberKey) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/hello", "/hello2", "/week2", "/detailed_*.html",
                        "/login", "/signup", "/error", "/css/**", "/js/**",
                        "/uploads/**", "/ws", "/images/**", "/fonts/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/board", "/board/{id:[0-9]+}").permitAll()
                .requestMatchers("/api/admin/**", "/admin", "/admin/**").hasRole("ADMIN")
                .requestMatchers("/testdb", "/testdb/**").hasAnyRole("ADMIN", "MANAGER")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/")
                    .failureUrl("/login?error").permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout")
                    .invalidateHttpSession(true).deleteCookies("JSESSIONID", "remember-me"))
            .rememberMe(remember -> remember.key(rememberKey).tokenValiditySeconds(7 * 24 * 60 * 60));
        return http.build();
    }
}
