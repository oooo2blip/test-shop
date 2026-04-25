package com.shop.config;

import com.shop.entity.Product;
import com.shop.entity.Role;
import com.shop.entity.User;
import com.shop.repository.ProductRepository;
import com.shop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    
    public DataInitializer(UserRepository userRepository, 
                          ProductRepository productRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setRealName("系统管理员");
            admin.setPhone("13800138000");
            userRepository.save(admin);
        }
        
        initializeProductBarcodes();
    }
    
    private void initializeProductBarcodes() {
        List<Product> productsWithoutBarcode = productRepository.findAll().stream()
                .filter(p -> p.getBarcode() == null || p.getBarcode().isEmpty())
                .toList();
        
        for (Product product : productsWithoutBarcode) {
            String barcode = generateBarcode(product.getId());
            product.setBarcode(barcode);
            productRepository.save(product);
        }
    }
    
    private String generateBarcode(Long productId) {
        return String.format("PRD%010d", productId);
    }
}
