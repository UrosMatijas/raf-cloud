package rs.raf.cloud.dto;

import lombok.Data;
import java.util.Set;

@Data
public class UpsertUserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private boolean admin;
    private Set<String> permissions;
}