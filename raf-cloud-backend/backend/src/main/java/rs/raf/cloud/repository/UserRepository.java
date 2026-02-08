package rs.raf.cloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.cloud.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
}