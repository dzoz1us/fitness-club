package ru.mirea.fitness.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mirea.fitness.backend.dto.AppUserCreateRequest;
import ru.mirea.fitness.backend.entity.UserRole;
import ru.mirea.fitness.backend.repository.AppUserRepository;
import ru.mirea.fitness.backend.service.AppUserService;

import java.nio.charset.StandardCharsets;

@Configuration
public class AdminBootstrap {

    @Bean
    ApplicationRunner bootstrapAdmin(
            AppUserRepository repository,
            AppUserService users,
            @Value("${app.bootstrap.username}") String username,
            @Value("${app.bootstrap.email}") String email,
            @Value("${app.bootstrap.password}") String password
    ) {
        return args -> {
            if (password.isBlank() || repository.count() != 0) {
                return;
            }

            if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("Bootstrap password must contain at least 8 characters and at most 72 UTF-8 bytes");
            }

            users.create(new AppUserCreateRequest(username, email, password, UserRole.ADMIN));
        };
    }
}
