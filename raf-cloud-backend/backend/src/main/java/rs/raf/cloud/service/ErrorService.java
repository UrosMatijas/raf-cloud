package rs.raf.cloud.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rs.raf.cloud.model.ErrorLog;
import rs.raf.cloud.model.Machine;
import rs.raf.cloud.model.User;
import rs.raf.cloud.repository.ErrorLogRepository;
import rs.raf.cloud.repository.MachineRepository;
import rs.raf.cloud.security.CurrentUserService;
import rs.raf.cloud.security.RequiresPermission;

import java.util.List;
import java.util.UUID;

@Service
public class ErrorService {

    private final ErrorLogRepository errorLogRepository;
    private final MachineRepository machineRepository;
    private final CurrentUserService currentUserService;

    @Autowired
    public ErrorService(ErrorLogRepository errorLogRepository, MachineRepository machineRepository, CurrentUserService currentUserService) {
        this.errorLogRepository = errorLogRepository;
        this.machineRepository = machineRepository;
        this.currentUserService = currentUserService;
    }

    @RequiresPermission("MACHINE_SEARCH")
    public List<ErrorLog> findAll() {
        User user = currentUserService.get();
        if (user.isAdmin()) {
            return errorLogRepository.findAll();
        }
        List<Machine> userMachines = machineRepository.findByActiveTrueAndCreatedBy(user);
        return errorLogRepository.findByMachineIn(userMachines);
    }
}