package rs.raf.cloud.security;

import org.springframework.stereotype.Service;
import rs.raf.cloud.model.User;

@Service
public class CurrentUserService {
    private static final ThreadLocal<User> CURRENT = new ThreadLocal<>();

    public void set(User user) {
        CURRENT.set(user);
    }

    public User get() {
        return CURRENT.get();
    }

    public void clear() {
        CURRENT.remove();
    }
}