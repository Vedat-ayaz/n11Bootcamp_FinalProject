package tr.com.vedatayaz.ecommerce.order.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUserContextFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class VedatSecurityConfig {

    private final VedatGatewayUserContextFilter gatewayUserContextFilter;
    private final tr.com.vedatayaz.ecommerce.order.idempotency.VedatIdempotencyFilter idempotencyFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**", "/api-docs/**", "/swagger-ui/**").permitAll()
                .requestMatchers("/api/internal/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(gatewayUserContextFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(idempotencyFilter, VedatGatewayUserContextFilter.class);

        return http.build();
    }
}
