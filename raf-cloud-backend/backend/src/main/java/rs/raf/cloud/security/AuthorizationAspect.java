package rs.raf.cloud.security;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import rs.raf.cloud.model.User;

@Aspect
@Component
@Slf4j
public class AuthorizationAspect {

    private final CurrentUserService currentUserService;

    public AuthorizationAspect(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @Pointcut("@annotation(requiresPermission)")
    public void callAt(RequiresPermission requiresPermission) {}

    @Around(value = "callAt(requiresPermission)", argNames = "pjp,requiresPermission")
    public Object around(ProceedingJoinPoint pjp, RequiresPermission requiresPermission) throws Throwable {
        User user = currentUserService.get();
        if (user == null) {
            throw new UnauthenticatedException();
        }
        String permission = requiresPermission.value();
        if (!user.isAdmin() && !user.getPermissions().contains(permission)) {
            throw new AccessDeniedException(permission);
        }
        return pjp.proceed();
    }
}