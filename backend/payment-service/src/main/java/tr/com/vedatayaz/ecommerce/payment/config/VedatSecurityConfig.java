package tr.com.vedatayaz.ecommerce.payment.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tr.com.vedatayaz.ecommerce.payment.security.VedatGatewayUserContextFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class VedatSecurityConfig {

    private final VedatGatewayUserContextFilter gatewayUserContextFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))
            // CSRF disabled globally, but callback endpoints are separately protected
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/payment/callback/**")
                .disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Health and documentation endpoints
                .requestMatchers("/actuator/**", "/api-docs/**", "/swagger-ui/**").permitAll()
                // 3DS callback from Iyzico (external POST from bank redirects)
                // These endpoints receive unencrypted POST from Iyzico, no authentication needed
                .requestMatchers("/api/payment/callback/**").permitAll()
                // 3DS HTML content for frontend iframe
                .requestMatchers("/api/payment/3ds/**").permitAll()
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(gatewayUserContextFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
