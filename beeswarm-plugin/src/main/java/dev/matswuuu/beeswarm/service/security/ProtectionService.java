package dev.matswuuu.beeswarm.service.security;

import dev.matswuuu.beeswarm.security.Protected;
import dev.matswuuu.beeswarm.security.ProtectionResult;
import dev.matswuuu.beeswarm.security.provider.ProtectionProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.game.cooldown.CooldownAspect;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"rawtypes", "unchecked"})
public class ProtectionService {

    Collection<ProtectionProvider> protectionProviders;

    public boolean isAllowed(User gamePlayer, Protected protectedObject) {
        var allowed = true;

        for (var provider : protectionProviders) {
            if (!provider.supports(protectedObject)) continue;

            var result = provider.getResult(gamePlayer, protectedObject);
            allowed = result != ProtectionResult.DENIED;
            break;
        }

        return allowed;
    }

}
