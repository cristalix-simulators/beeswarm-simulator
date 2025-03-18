package dev.matswuuu.beeswarm.aop.security;

import dev.matswuuu.beeswarm.annotation.security.Protecting;
import dev.matswuuu.beeswarm.security.Protected;
import dev.matswuuu.beeswarm.service.security.ProtectionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.game.cooldown.CooldownAspect;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.ConversionService;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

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
