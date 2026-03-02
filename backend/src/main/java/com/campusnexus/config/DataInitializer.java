package com.campusnexus.config;

import com.campusnexus.entity.AppUser;
import com.campusnexus.entity.Resource;
import com.campusnexus.entity.Role;
import com.campusnexus.repository.AppUserRepository;
import com.campusnexus.repository.ResourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(AppUserRepository users, ResourceRepository resources, PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);

                AppUser user = new AppUser();
                user.setUsername("user");
                user.setPassword(encoder.encode("user123"));
                user.setRole(Role.USER);
                users.saveAll(List.of(admin, user));
            }
            if (resources.count() == 0) {
                resources.saveAll(List.of(
                        create("LH-A101", "Lecture Hall", "Block A", 150),
                        create("Lab-01", "Computer Lab", "Tech Building", 40),
                        create("MR-1", "Meeting Room", "Admin Building", 10),
                        create("Main Auditorium", "Auditorium", "Central", 500),
                        create("Epson Projector X1", "Equipment", "Asset Store", null),
                        create("DSLR Camera Canon", "Equipment", "Media Room", null),
                        create("AI Lab", "Research Lab", "Innovation Wing", 30)
                ));
            }
        };
    }

    private Resource create(String name, String category, String location, Integer capacity) {
        Resource r = new Resource();
        r.setName(name);
        r.setCategory(category);
        r.setLocation(location);
        r.setCapacity(capacity);
        return r;
    }
}
