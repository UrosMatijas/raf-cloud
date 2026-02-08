package rs.raf.cloud.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.raf.cloud.model.*;
import rs.raf.cloud.repository.ErrorLogRepository;
import rs.raf.cloud.repository.MachineRepository;
import rs.raf.cloud.repository.ScheduledOperationRepository;
import rs.raf.cloud.security.CurrentUserService;
import rs.raf.cloud.security.RequiresPermission;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
@EnableScheduling
@Slf4j
public class MachineService {

    private final MachineRepository machineRepository;
    private final ErrorLogRepository errorLogRepository;
    private final ScheduledOperationRepository scheduledOperationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final CurrentUserService currentUserService;

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(5);

    @Autowired
    public MachineService(MachineRepository machineRepository,
                          ErrorLogRepository errorLogRepository,
                          ScheduledOperationRepository scheduledOperationRepository,
                          SimpMessagingTemplate messagingTemplate,
                          CurrentUserService currentUserService) {
        this.machineRepository = machineRepository;
        this.errorLogRepository = errorLogRepository;
        this.scheduledOperationRepository = scheduledOperationRepository;
        this.messagingTemplate = messagingTemplate;
        this.currentUserService = currentUserService;
    }

    private void broadcastMachine(Machine machine) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", machine.getId().toString());
        dto.put("name", machine.getName());
        dto.put("state", machine.getState());
        dto.put("busy", machine.isBusy());
        dto.put("active", machine.isActive());
        messagingTemplate.convertAndSend("/topic/machines", dto);
    }

    @Transactional
    @RequiresPermission("MACHINE_CREATE")
    public Machine create(String name) {
        User user = currentUserService.get();
        Machine machine = Machine.builder()
                .name(name)
                .state(MachineState.OFF)
                .busy(false)
                .active(true)
                .createdAt(LocalDateTime.now())
                .createdBy(user)
                .build();
        machine = machineRepository.save(machine);
        broadcastMachine(machine);
        return machine;
    }

    @RequiresPermission("MACHINE_SEARCH")
    public List<Machine> search(String name, List<MachineState> states, LocalDate from, LocalDate to) {
        User user = currentUserService.get();
        List<Machine> machines;
        if (user.isAdmin()) {
            machines = machineRepository.findByActiveTrue();
        } else {
            machines = machineRepository.findByActiveTrueAndCreatedBy(user);
        }
        return machines.stream()
                .filter(m -> {
                    if (name != null && !name.isBlank()) {
                        return m.getName().toLowerCase().contains(name.toLowerCase());
                    }
                    return true;
                })
                .filter(m -> {
                    if (states != null && !states.isEmpty()) {
                        return states.contains(m.getState());
                    }
                    return true;
                })
                .filter(m -> {
                    if (from != null && to != null) {
                        LocalDate date = m.getCreatedAt().toLocalDate();
                        return (date.isEqual(from) || date.isAfter(from)) && (date.isEqual(to) || date.isBefore(to));
                    } else if (from != null) {
                        return !m.getCreatedAt().toLocalDate().isBefore(from);
                    } else if (to != null) {
                        return !m.getCreatedAt().toLocalDate().isAfter(to);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @RequiresPermission("MACHINE_DESTROY")
    public void destroy(UUID id) {
        Machine machine = machineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Machine not found"));
        if (machine.isBusy() || machine.getState() != MachineState.OFF) {
            throw new IllegalStateException("Machine must be OFF and not busy to destroy");
        }
        machine.setActive(false);
        machineRepository.save(machine);
        broadcastMachine(machine);
    }

    @Transactional
    @RequiresPermission("MACHINE_START")
    public void start(UUID id) {
        Machine machine = machineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Machine not found"));
        if (machine.isBusy()) {
            throw new IllegalStateException("Machine is busy performing another operation");
        }
        if (machine.getState() != MachineState.OFF) {
            throw new IllegalStateException("Machine must be OFF to start");
        }
        initiateAsyncOperation(machine, Operation.START);
    }

    @Transactional
    @RequiresPermission("MACHINE_STOP")
    public void stop(UUID id) {
        Machine machine = machineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Machine not found"));
        if (machine.isBusy()) {
            throw new IllegalStateException("Machine is busy performing another operation");
        }
        if (machine.getState() != MachineState.ON) {
            throw new IllegalStateException("Machine must be ON to stop");
        }
        initiateAsyncOperation(machine, Operation.STOP);
    }

    @Transactional
    @RequiresPermission("MACHINE_RESTART")
    public void restart(UUID id) {
        Machine machine = machineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Machine not found"));
        if (machine.isBusy()) {
            throw new IllegalStateException("Machine is busy performing another operation");
        }
        if (machine.getState() != MachineState.ON) {
            throw new IllegalStateException("Machine must be ON to restart");
        }
        initiateAsyncOperation(machine, Operation.RESTART);
    }

    @Transactional
    @RequiresPermission("MACHINE_START")
    public void scheduleStart(UUID id, LocalDateTime when) {
        scheduleOperation(id, Operation.START, when);
    }

    @Transactional
    @RequiresPermission("MACHINE_STOP")
    public void scheduleStop(UUID id, LocalDateTime when) {
        scheduleOperation(id, Operation.STOP, when);
    }

    @Transactional
    @RequiresPermission("MACHINE_RESTART")
    public void scheduleRestart(UUID id, LocalDateTime when) {
        scheduleOperation(id, Operation.RESTART, when);
    }

    private void scheduleOperation(UUID id, Operation operation, LocalDateTime when) {
        Machine machine = machineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Machine not found"));
        if (when.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Scheduled time must be in the future");
        }
        ScheduledOperation op = ScheduledOperation.builder()
                .machine(machine)
                .operation(operation)
                .scheduledTime(when)
                .processed(false)
                .build();
        scheduledOperationRepository.save(op);
    }

    private void initiateAsyncOperation(Machine machine, Operation operation) {
        machine.setBusy(true);
        machineRepository.save(machine);
        broadcastMachine(machine);
        long delayMillis = 10000L + ThreadLocalRandom.current().nextLong(0, 5000);
        switch (operation) {
            case START -> {
                executor.schedule(() -> {
                    processStart(machine.getId());
                }, delayMillis, TimeUnit.MILLISECONDS);
            }
            case STOP -> {
                executor.schedule(() -> {
                    processStop(machine.getId());
                }, delayMillis, TimeUnit.MILLISECONDS);
            }
            case RESTART -> {
                long half = delayMillis / 2;
                executor.schedule(() -> {
                    processStopPart(machine.getId());
                    executor.schedule(() -> processStart(machine.getId()), half, TimeUnit.MILLISECONDS);
                }, half, TimeUnit.MILLISECONDS);
            }
        }
    }

    @Transactional
    protected void processStart(UUID id) {
        Machine m = machineRepository.findById(id).orElse(null);
        if (m == null) return;
        m.setState(MachineState.ON);
        m.setBusy(false);
        machineRepository.save(m);
        broadcastMachine(m);
    }

    @Transactional
    protected void processStop(UUID id) {
        Machine m = machineRepository.findById(id).orElse(null);
        if (m == null) return;
        m.setState(MachineState.OFF);
        m.setBusy(false);
        machineRepository.save(m);
        broadcastMachine(m);
    }

    @Transactional
    protected void processStopPart(UUID id) {
        Machine m = machineRepository.findById(id).orElse(null);
        if (m == null) return;
        m.setState(MachineState.OFF);
        machineRepository.save(m);
        broadcastMachine(m);
    }

    @Scheduled(fixedDelay = 10000)
    public void processScheduledOperations() {
        List<ScheduledOperation> due = scheduledOperationRepository.findDueOperations(LocalDateTime.now());
        for (ScheduledOperation op : due) {
            try {
                handleScheduledOperation(op);
            } catch (Exception e) {
                log.error("Error processing scheduled operation {}: {}", op.getId(), e.getMessage());
            }
        }
    }

    @Transactional
    protected void handleScheduledOperation(ScheduledOperation op) {
        if (op.isProcessed()) return;
        Machine machine = op.getMachine();
        machine = machineRepository.findById(machine.getId()).orElse(machine);
        boolean canExecute = false;
        switch (op.getOperation()) {
            case START -> canExecute = !machine.isBusy() && machine.getState() == MachineState.OFF;
            case STOP -> canExecute = !machine.isBusy() && machine.getState() == MachineState.ON;
            case RESTART -> canExecute = !machine.isBusy() && machine.getState() == MachineState.ON;
        }
        if (canExecute) {
            op.setProcessed(true);
            scheduledOperationRepository.save(op);
            initiateAsyncOperation(machine, op.getOperation());
        } else {
            ErrorLog err = ErrorLog.builder()
                    .machine(machine)
                    .operation(op.getOperation())
                    .whenAt(LocalDateTime.now())
                    .message("Scheduled operation could not execute due to invalid machine state")
                    .build();
            errorLogRepository.save(err);
            op.setProcessed(true);
            scheduledOperationRepository.save(op);
        }
    }
}