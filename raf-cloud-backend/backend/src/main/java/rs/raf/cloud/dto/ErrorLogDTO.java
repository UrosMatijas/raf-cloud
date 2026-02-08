package rs.raf.cloud.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ErrorLogDTO {
    private UUID id;
    private String machineId;
    private String operation;
    private LocalDateTime whenAt;
    private String message;
}