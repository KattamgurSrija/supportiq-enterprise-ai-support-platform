
package supportiq_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        var customer = User.builder()
                .username("customer")
                .password(passwordEncoder.encode("customer123"))
                .roles("CUSTOMER")
                .build();

        var agent = User.builder()
                .username("agent")
                .password(passwordEncoder.encode("agent123"))
                .roles("AGENT")
                .build();

        return new InMemoryUserDetailsManager(customer, agent);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/hello",
                                "/about",
                                "/status"
                        ).permitAll()

                        // Login verification endpoint
                        .requestMatchers("/api/auth/me")
                        .authenticated()

                        // Customers and agents can submit tickets
                        .requestMatchers(HttpMethod.POST, "/api/tickets")
                        .hasAnyRole("CUSTOMER", "AGENT")

                        // Only agents can access AI features
                        .requestMatchers("/api/ai/**")
                        .hasRole("AGENT")

                        // Only agents can view and manage tickets
                        .requestMatchers("/api/tickets/**")
                        .hasRole("AGENT")

                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
