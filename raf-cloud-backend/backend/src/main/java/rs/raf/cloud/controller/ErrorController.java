package rs.raf.cloud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.raf.cloud.dto.ErrorLogDTO;
import rs.raf.cloud.model.ErrorLog;
import rs.raf.cloud.service.ErrorService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/errors")
public class ErrorController {

    private final ErrorService errorService;

    @Autowired
    public ErrorController(ErrorService errorService) {
        this.errorService = errorService;
    }

    @GetMapping
    public ResponseEntity<List<ErrorLogDTO>> all() {
        List<ErrorLogDTO> dtos = errorService.findAll().stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private ErrorLogDTO toDto(ErrorLog log) {
        return ErrorLogDTO.builder()
                .id(log.getId())
                .machineId(log.getMachine().getId().toString())
                .operation(log.getOperation().name())
                .whenAt(log.getWhenAt())
                .message(log.getMessage())
                .build();
    }
}