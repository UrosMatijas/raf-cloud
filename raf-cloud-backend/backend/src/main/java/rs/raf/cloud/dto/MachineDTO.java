package rs.raf.cloud.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MachineDTO {
    private UUID id;
    private String name;
    private String state;
    private boolean busy;
    private boolean active;
    private LocalDateTime createdAt;
    private String createdByEmail;
}