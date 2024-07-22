package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TokenLinkManager implements Listener {

    TokenService tokenService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        var user = event.getGamePlayer();
        var fb = event.getFlowerBlock();
        if (fb == null) return;

        tokenService.collectAll(user.getPlayer());

        var location = fb.getLocation();
        new AdvancedModTransfer()
                .writeInt(location.getBlockX())
                .writeInt(location.getBlockY() + 1)
                .writeInt(location.getBlockZ())
                .send("bss:token_link", user);
    }

}
