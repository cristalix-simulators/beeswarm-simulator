package dev.matswuuu.beeswarm.security.provider;

import dev.matswuuu.beeswarm.security.Protected;
import dev.matswuuu.beeswarm.security.ProtectionResult;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

public interface ProtectionProvider<T extends Protected> {

    boolean supports(Object protectedObject);

    ProtectionResult getResult(User gamePlayer, T protectedObject);

}
