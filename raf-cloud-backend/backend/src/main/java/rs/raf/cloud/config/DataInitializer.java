package rs.raf.cloud.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import rs.raf.cloud.model.User;
import rs.raf.cloud.repository.UserRepository;

import java.util.Arrays;
import java.util.HashSet;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin@raf.rs");
            admin.setPasswordHash(passwordEncoder.encode("admin"));
            admin.setAdmin(true);
            admin.setPermissions(new HashSet<>());
            Arrays.stream(rs.raf.cloud.model.Permission.values()).forEach(p -> admin.getPermissions().add(p.name()));
            userRepository.save(admin);
        }
    }
}