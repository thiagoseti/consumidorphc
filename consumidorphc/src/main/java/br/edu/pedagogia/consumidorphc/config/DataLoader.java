package br.edu.pedagogia.consumidorphc.config;

import br.edu.pedagogia.consumidorphc.model.Role;
import br.edu.pedagogia.consumidorphc.model.Usuario;
import br.edu.pedagogia.consumidorphc.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner initUsuarios(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            if (usuarioRepository.findByUsername("professor").isEmpty()) {

                Usuario professor = new Usuario();
                professor.setUsername("professor");
                professor.setPassword(passwordEncoder.encode("123456"));
                professor.setRole(Role.PROFESSOR);

                usuarioRepository.save(professor);
            }

            if (usuarioRepository.findByUsername("moderador").isEmpty()) {

                Usuario moderador = new Usuario();
                moderador.setUsername("moderador");
                moderador.setPassword(passwordEncoder.encode("123456"));
                moderador.setRole(Role.MODERADOR);

                usuarioRepository.save(moderador);
            }

        };
    }
}
