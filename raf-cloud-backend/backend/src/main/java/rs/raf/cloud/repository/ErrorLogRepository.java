package rs.raf.cloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.raf.cloud.model.ErrorLog;
import rs.raf.cloud.model.Machine;

import java.util.List;
import java.util.UUID;

public interface ErrorLogRepository extends JpaRepository<ErrorLog, UUID> {
    List<ErrorLog> findByMachineIn(List<Machine> machines);
}