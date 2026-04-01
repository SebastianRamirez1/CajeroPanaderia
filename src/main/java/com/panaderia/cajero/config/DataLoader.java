package com.panaderia.cajero.config;

import com.panaderia.cajero.model.Category;
import com.panaderia.cajero.model.Product;
import com.panaderia.cajero.model.UserAccount;
import com.panaderia.cajero.model.UserRole;
import com.panaderia.cajero.repository.CategoryRepository;
import com.panaderia.cajero.repository.ProductRepository;
import com.panaderia.cajero.repository.UserAccountRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadDemoData(CategoryRepository categoryRepository,
                                   ProductRepository productRepository,
                                   UserAccountRepository userAccountRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (userAccountRepository.count() == 0) {
                userAccountRepository.save(new UserAccount("Administrador General", "admin", passwordEncoder.encode("Admin123*"), UserRole.ADMIN));
                userAccountRepository.save(new UserAccount("Caja Principal", "cajero", passwordEncoder.encode("Caja123*"), UserRole.CAJERO));
                userAccountRepository.save(new UserAccount("Supervisor Turno", "supervisor", passwordEncoder.encode("Super123*"), UserRole.SUPERVISOR));
            }

            if (categoryRepository.count() > 0 || productRepository.count() > 0) {
                return;
            }

            Category panaderia = categoryRepository.save(new Category("Panaderia"));
            Category pasteleria = categoryRepository.save(new Category("Pasteleria"));
            Category bebidas = categoryRepository.save(new Category("Bebidas"));

            productRepository.save(new Product("PAN-001", "Pan frances", "Pan fresco del dia", new BigDecimal("800"), 120, panaderia));
            productRepository.save(new Product("PAN-002", "Croissant", "Croissant de mantequilla", new BigDecimal("3500"), 45, panaderia));
            productRepository.save(new Product("PAS-001", "Torta de chocolate", "Porcion individual", new BigDecimal("7000"), 18, pasteleria));
            productRepository.save(new Product("BEB-001", "Cafe americano", "Cafe caliente 12 oz", new BigDecimal("4000"), 60, bebidas));
            productRepository.save(new Product("BEB-002", "Chocolate caliente", "Bebida tradicional", new BigDecimal("4500"), 35, bebidas));
        };
    }
}
