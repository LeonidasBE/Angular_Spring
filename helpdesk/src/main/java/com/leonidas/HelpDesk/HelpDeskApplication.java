package com.leonidas.HelpDesk;

import com.leonidas.HelpDesk.api.entity.User;
import com.leonidas.HelpDesk.api.enums.ProfileEnum;
import com.leonidas.HelpDesk.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.util.Assert;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class HelpDeskApplication {

    public static void main(String[] args) {
        SpringApplication.run(HelpDeskApplication.class, args);
    }

    @Bean
    @Profile("dev & !prod & !test")
    @ConditionalOnProperty(name = "app.admin.enabled", havingValue = "true")
    CommandLineRunner init(UserRepository users, PasswordEncoder encoder,
                           @Value("${ADMIN_EMAIL}") String email,
                           @Value("${ADMIN_PASSWORD}") String password) {
        return args -> {
            Assert.hasText(email, "ADMIN_EMAIL is required");
            Assert.hasText(password, "ADMIN_PASSWORD is required");
            if (users.findByEmail(email) == null) {
                User admin = new User();
                admin.setEmail(email);
                admin.setPassword(encoder.encode(password));
                admin.setProfile(ProfileEnum.ROLE_ADMIN);
                users.insert(admin);
            }
        };
    }
}
