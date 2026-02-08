package rs.raf.cloud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.raf.cloud.dto.MachineDTO;
import rs.raf.cloud.model.Machine;
import rs.raf.cloud.model.MachineState;
import rs.raf.cloud.model.Operation;
import rs.raf.cloud.service.MachineService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/machines")
public class MachineController {

    private final MachineService machineService;

    @Autowired
    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    @GetMapping
    public ResponseEntity<List<MachineDTO>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<String> states,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<MachineState> st = null;
        if (states != null && !states.isEmpty()) {
            st = states.stream().map(s -> MachineState.valueOf(s.toUpperCase())).collect(Collectors.toList());
        }
        List<Machine> machines = machineService.search(name, st, from, to);
        List<MachineDTO> dtos = machines.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<MachineDTO> create(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        Machine machine = machineService.create(name);
        return ResponseEntity.ok(toDto(machine));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> start(@PathVariable UUID id) {
        machineService.start(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/stop")
    public ResponseEntity<Void> stop(@PathVariable UUID id) {
        machineService.stop(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/restart")
    public ResponseEntity<Void> restart(@PathVariable UUID id) {
        machineService.restart(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/destroy")
    public ResponseEntity<Void> destroy(@PathVariable UUID id) {
        machineService.destroy(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/schedule")
    public ResponseEntity<Void> schedule(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        String opStr = body.get("operation");
        String whenStr = body.get("when");
        Operation op = Operation.valueOf(opStr.toUpperCase());
        LocalDateTime when;
        try {
            when = LocalDateTime.parse(whenStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use ISO-8601");
        }
        switch (op) {
            case START -> machineService.scheduleStart(id, when);
            case STOP -> machineService.scheduleStop(id, when);
            case RESTART -> machineService.scheduleRestart(id, when);
        }
        return ResponseEntity.accepted().build();
    }

    private MachineDTO toDto(Machine machine) {
        return MachineDTO.builder()
                .id(machine.getId())
                .name(machine.getName())
                .state(machine.getState().name())
                .busy(machine.isBusy())
                .active(machine.isActive())
                .createdAt(machine.getCreatedAt())
                .createdByEmail(machine.getCreatedBy().getEmail())
                .build();
    }
}