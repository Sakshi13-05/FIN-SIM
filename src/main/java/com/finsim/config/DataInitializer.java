package com.finsim.config;

import com.finsim.model.User;
import com.finsim.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class DataInitializer {

    @Bean
    @Profile("dev")
    CommandLineRunner seedDemoUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }
            User deepak = new User("deepak", "pass123", "9876543210", "deepak@example.com", "male");
            deepak.setBalance(5000);
            deepak.setWlimit(2000);

            User priya = new User("priya", "pass123", "9123456780", "priya@example.com", "female");
            priya.setBalance(3000);
            priya.setWlimit(1500);

            userRepository.save(deepak);
            userRepository.save(priya);
        };
    }
}
