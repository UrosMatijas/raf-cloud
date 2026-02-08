package rs.raf.cloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.cloud.model.Machine;
import rs.raf.cloud.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MachineRepository extends JpaRepository<Machine, UUID> {
    List<Machine> findByActiveTrueAndCreatedBy(User createdBy);
    List<Machine> findByActiveTrue();
}