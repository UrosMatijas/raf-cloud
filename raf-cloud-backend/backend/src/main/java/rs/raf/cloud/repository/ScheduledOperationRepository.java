package rs.raf.cloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.raf.cloud.model.ScheduledOperation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ScheduledOperationRepository extends JpaRepository<ScheduledOperation, UUID> {

    @Query("SELECT s FROM ScheduledOperation s WHERE s.processed = false AND s.scheduledTime <= :now")
    List<ScheduledOperation> findDueOperations(@Param("now") LocalDateTime now);
}