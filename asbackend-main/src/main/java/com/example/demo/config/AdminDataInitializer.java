package com.example.demo.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.demo.entity.Users;
import com.example.demo.entity.Wallet;
import com.example.demo.entity.enums.Role;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WalletRepository;

@Configuration
public class AdminDataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   WalletRepository walletRepository,
                                   BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            String adminEmail = "camelq143@gmail.com";

            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                // ✅ Create Admin User
                Users admin = new Users();
                admin.setName("Mahesh Erukulla");
                admin.setEmail(adminEmail);
                admin.setPhoneNumber("9059614343");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole(Role.ADMIN);
                admin.setStatus("ACTIVE");
                admin.setIsFirstOrder(true);

                Users savedAdmin = userRepository.save(admin);

                // ✅ Create Wallet for Admin
                Wallet wallet = new Wallet();
                wallet.setUser(savedAdmin);
                wallet.setWalletBalance(BigDecimal.ZERO);
                wallet.setIsAdmin(true);

                walletRepository.save(wallet);

                System.out.println("✅ Admin user and wallet seeded: " + adminEmail);
            }
        };
    }
}
