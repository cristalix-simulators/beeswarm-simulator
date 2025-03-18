package dev.matswuuu.beeswarm.security.provider;

import dev.matswuuu.beeswarm.security.BeeProtected;
import dev.matswuuu.beeswarm.security.ProtectionResult;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.context.event.GenericApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class BeeProtectionProvider
        implements ProtectionProvider<BeeProtected> {

    @Override
    public boolean supports(Object protectedObject) {
        return protectedObject instanceof BeeProtected;
    }

    @Override
    public ProtectionResult getResult(User gamePlayer,
                                      BeeProtected protectedObject) {
        var beesAmount = gamePlayer.getBees().getAmount();
        var required = protectedObject.getBeesRequired();
        if (beesAmount < required) {
            return ProtectionResult.ALLOWED;
        } else if (gamePlayer.getPlayer().hasPermission(BeeProtected.BYPASS_PERMISSION)) {
            return ProtectionResult.BYPASSED;
        } else {
            return ProtectionResult.DENIED;
        }
    }

}
