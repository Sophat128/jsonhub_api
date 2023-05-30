package com.example.jsonhubapi.config;

import com.example.jsonhubapi.features.auth.AuthServiceImpl;
import com.example.jsonhubapi.jwt.JwtAuthEntryPoint;
import com.example.jsonhubapi.jwt.JwtTokenFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
public class DataBaseSecurity{

    private final AuthServiceImpl authServiceImpl;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenFilter jwtTokenFilter;
    private final JwtAuthEntryPoint authEntryPoint;

    public DataBaseSecurity(AuthServiceImpl authServiceImpl, PasswordEncoder passwordEncoder, JwtTokenFilter jwtTokenFilter, JwtAuthEntryPoint authEntryPoint) {
        this.authServiceImpl = authServiceImpl;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenFilter = jwtTokenFilter;
        this.authEntryPoint = authEntryPoint;
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authServiceImpl);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors();
        http
                .csrf()
                .disable()
                .authorizeHttpRequests(request -> request
                        .requestMatchers("api/login").permitAll()
                        .requestMatchers("api/verification").permitAll()
                        .requestMatchers("api/resend-code").permitAll()
                        .requestMatchers("api/reset-password/{email}").permitAll()
                        .requestMatchers("api/forget-password").permitAll()
                        .requestMatchers("api/gmail/register").permitAll()
                        .requestMatchers("api/gmail/login").permitAll()
                        .requestMatchers("api/all-info-public-project").permitAll()
                        .requestMatchers("api/all-user-info").permitAll()
                        .requestMatchers("api/file-images").permitAll()
                        .requestMatchers("api/post-data-endpoint").permitAll()
                        .requestMatchers("api/delete-data-endpoint").permitAll()
                        .requestMatchers("api/update-data-endpoint").permitAll()
                        .requestMatchers("api/{route}").permitAll()
                        .requestMatchers("api/mock/**").permitAll()
                        .requestMatchers("api/endpoint-url/**").permitAll()
                        .requestMatchers("/api/register",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger/ui.html").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling()
                .authenticationEntryPoint(authEntryPoint)
                .and()
                .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
