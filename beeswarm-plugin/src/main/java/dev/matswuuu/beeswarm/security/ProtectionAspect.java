package dev.matswuuu.beeswarm.security;

import dev.matswuuu.beeswarm.security.annotation.Protecting;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProtectionAspect {

    ProtectionService protectionService;

    private User getGamePlayer(Object[] args) {
        return (User) Arrays.stream(args)
                .filter(arg -> arg instanceof User)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Protecting method must have game player parameter"));
    }

    private Protected getProtectedObject(Object[] args) {
        return (Protected) Arrays.stream(args)
                .filter(arg -> arg instanceof Protected)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Protecting method must have protected object parameter"));
    }

    @Around("@annotation(protectingAnnotation)")
    @SneakyThrows
    public Object onMethodInvoke(ProceedingJoinPoint proceedingJoinPoint,
                                 Protecting protectingAnnotation) {
        var args = proceedingJoinPoint.getArgs();
        var gamePlayer = getGamePlayer(args);
        var protectedObject = getProtectedObject(args);
        var allow = protectionService.isAllowed(gamePlayer, protectedObject);
        if (allow) {
            return proceedingJoinPoint.proceed();
        } else {
            var player = gamePlayer.getPlayer();
            player.sendMessage(protectingAnnotation.message());
        }

        return null;
    }

}
