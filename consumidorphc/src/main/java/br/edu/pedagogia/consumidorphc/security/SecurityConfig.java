package br.edu.pedagogia.consumidorphc.security;

import br.edu.pedagogia.consumidorphc.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .userDetailsService(customUserDetailsService)
                .authorizeHttpRequests(auth -> auth
                        // Liberar login, recursos estáticos e H2 (se usar)
                        .requestMatchers("/login", "/css/**", "/js/**", "/img/**").permitAll()

                        // Regra explícita para a página de pendentes (além do @PreAuthorize)
                        .requestMatchers("/uso/pendentes", "/uso/aprovar/**").hasRole("MODERADOR")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/uso/listar", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout") // Define a URL de logout
                        .logoutSuccessUrl("/login?logout") // Redireciona para o login com a mensagem de sucesso
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}