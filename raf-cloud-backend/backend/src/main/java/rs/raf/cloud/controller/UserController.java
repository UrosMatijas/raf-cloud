package rs.raf.cloud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.raf.cloud.dto.UpsertUserRequest;
import rs.raf.cloud.dto.UserDTO;
import rs.raf.cloud.model.User;
import rs.raf.cloud.service.UserService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> all() {
        List<UserDTO> dtos = userService.findAll().stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getOne(@PathVariable UUID id) {
        UserDTO dto = toDto(userService.findOne(id));
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<UserDTO> create(@RequestBody UpsertUserRequest req) {
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPasswordHash(req.getPassword());
        user.setAdmin(req.isAdmin());
        user.setPermissions(req.getPermissions());
        User saved = userService.create(user);
        return ResponseEntity.ok(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> update(@PathVariable UUID id, @RequestBody UpsertUserRequest req) {
        User upd = new User();
        upd.setFirstName(req.getFirstName());
        upd.setLastName(req.getLastName());
        upd.setEmail(req.getEmail());
        upd.setPasswordHash(req.getPassword());
        upd.setAdmin(req.isAdmin());
        upd.setPermissions(req.getPermissions());
        User saved = userService.update(id, upd);
        return ResponseEntity.ok(toDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private UserDTO toDto(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .admin(user.isAdmin())
                .permissions(user.getPermissions())
                .build();
    }
}