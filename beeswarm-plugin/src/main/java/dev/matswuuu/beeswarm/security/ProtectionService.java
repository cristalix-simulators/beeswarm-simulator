package dev.matswuuu.beeswarm.security;

import dev.matswuuu.beeswarm.security.provider.ProtectionProvider;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"rawtypes", "unchecked"})
public class ProtectionService {

    Collection<ProtectionProvider> protectionProviders;

    public boolean isAllowed(User gamePlayer, Protected protectedObject) {
        for (var provider : protectionProviders) {
            if (!provider.supports(protectedObject)) continue;

            var result = provider.getResult(gamePlayer, protectedObject);
            if (result == ProtectionResult.DENIED) return false;
        }

        return true;
    }

}
