package com.agrowmart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final AdminJwtAuthenticationFilter adminJwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter,
                          AdminJwtAuthenticationFilter adminJwtAuthenticationFilter) {
        this.jwtFilter = jwtFilter;
        this.adminJwtAuthenticationFilter = adminJwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // 1. Explicitly allow origins using patterns
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",
                "http://localhost:*",
                "http://127.0.0.1:*",
                "http://192.168.*:*",
                "https://*.vercel.app",
                "https://agrowmart.vercel.app",
                "capacitor://localhost",
                "http://localhost",
                "https://agrowmart-admin-panal.vercel.app"
                
        ));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        
        // 2. FIXED: Explicitly list headers. DO NOT USE "*" with allowCredentials(true)
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "Cache-Control",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            .authorizeHttpRequests(auth -> auth
                // Public Endpoints
                .requestMatchers(
                        "/api/admin/auth/**",          
                        "/api/auth/**",
                        "/api/send-otp",
                        "api/verify-otp",
                        "/api/forgot-password-email",
                        "api/verify-otp-email-reset",
                        "/api/customer/auth/**",
                        "/api/farmer/**",
                        "/api/social/**",
                        "/api/public/**",
                        "/api/products/search",
                        "/api/shops/search",
                        "/api/doctors/all",
                        "/api/doctors/{id}",
                        "/api/notification/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html"
                ).permitAll()

                // Website Content GET access
                .requestMatchers(HttpMethod.GET,
                        "/api/products/**",
                        "/api/women-products/**",
                        "/api/v1/agri/products/**",
                        "/api/categories/**",
                        "/api/admin/website-content/**" 
                ).permitAll()

                .requestMatchers("/webhook/razorpay", "/api/v1/subscription/webhook").permitAll()
                .requestMatchers("/ws/**", "/ws").permitAll()

                // Protected Endpoints
                .requestMatchers("/api/customer/**").hasAuthority("CUSTOMER")
                .requestMatchers("/api/orders/vendor/**", "/api/products/**").hasAnyAuthority("VEGETABLE", "DAIRY", "SEAFOODMEAT", "WOMEN", "FARMER", "AGRI")
                .requestMatchers("/api/admin/**").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/v1/super/**").hasAuthority("SUPER_ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(adminJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}