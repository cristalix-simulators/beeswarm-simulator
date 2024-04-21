package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.hive.bee.abilities.boost.BoostAbility;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class TokenLinkManager implements Listener {

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        val player = event.getPlayer();
        new ModTransfer().send("bss:token_link", player);
    }

}
