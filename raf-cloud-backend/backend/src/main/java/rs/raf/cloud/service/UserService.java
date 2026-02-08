package rs.raf.cloud.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.raf.cloud.model.Permission;
import rs.raf.cloud.model.User;
import rs.raf.cloud.repository.UserRepository;
import rs.raf.cloud.security.RequiresPermission;
import rs.raf.cloud.security.UnauthenticatedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @RequiresPermission("USER_READ")
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @RequiresPermission("USER_READ")
    public User findOne(UUID id) {
        return userRepository.findById(id).orElseThrow(UnauthenticatedException::new);
    }

    @Transactional
    @RequiresPermission("USER_CREATE")
    public User create(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        // Hash password
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        return userRepository.save(user);
    }

    @Transactional
    @RequiresPermission("USER_UPDATE")
    public User update(UUID id, User updated) {
        User existing = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!existing.getEmail().equals(updated.getEmail())) {
            if (userRepository.findByEmail(updated.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Email already exists");
            }
            existing.setEmail(updated.getEmail());
        }
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setAdmin(updated.isAdmin());
        existing.setPermissions(updated.getPermissions());
        if (updated.getPasswordHash() != null && !updated.getPasswordHash().isBlank()) {
            existing.setPasswordHash(passwordEncoder.encode(updated.getPasswordHash()));
        }
        return userRepository.save(existing);
    }

    @Transactional
    @RequiresPermission("USER_DELETE")
    public void delete(UUID id) {
        userRepository.deleteById(id);
    }
}