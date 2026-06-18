package com.avaliacao.hitl.config;

import com.avaliacao.hitl.model.User;
import com.avaliacao.hitl.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(User.builder()
                        .nome("Prof. Maria Silva")
                        .email("professor@escola.com")
                        .password(encoder.encode("123456"))
                        .role(User.Role.TEACHER)
                        .build());

                userRepository.save(User.builder()
                        .nome("João Aluno")
                        .email("aluno@escola.com")
                        .password(encoder.encode("123456"))
                        .role(User.Role.STUDENT)
                        .build());

                log.info("=======================================================");
                log.info("Dados de teste criados:");
                log.info("  Professor: professor@escola.com / 123456");
                log.info("  Aluno:     aluno@escola.com / 123456");
                log.info("=======================================================");
            }
        };
    }
}
