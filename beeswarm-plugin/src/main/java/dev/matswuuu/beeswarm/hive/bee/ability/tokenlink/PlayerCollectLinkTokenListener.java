package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCollectLinkTokenListener {

    TokenService tokenService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<TokenLink> event) {
        var user = event.getGamePlayer();
        var flowerBlock = event.getFlowerBlock();
        if (flowerBlock == null) return;

        tokenService.collectAll(user.getPlayer());

        var location = flowerBlock.getLocation();
        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user,
                event.getToken().getName(),
                location.getX(),
                location.getY() + 1,
                location.getZ()
        );
    }

}
