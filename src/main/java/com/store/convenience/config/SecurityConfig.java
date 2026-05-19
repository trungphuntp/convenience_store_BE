package com.store.convenience.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // ❌ Tắt CSRF vì dùng JWT (stateless)
            .csrf(csrf -> csrf.disable())

                // ❌ Không dùng session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // ✅ Phân quyền theo URL
                .authorizeHttpRequests(auth -> auth
                        // Public APIs

//                        .requestMatchers("/api/auth/**").permitAll()
//                        .requestMatchers("/api/products/**").permitAll()

                        // Admin only
//                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                                .anyRequest().permitAll()
                        // User login required
//                        .anyRequest().authenticated()
                )
                // Disable để khi bị lỗi không tự chuyển sang html mặc định
//                .oauth2Login(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable) // Tắt Basic Auth
                .formLogin(AbstractHttpConfigurer::disable); // Tắt form login mặc định
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
