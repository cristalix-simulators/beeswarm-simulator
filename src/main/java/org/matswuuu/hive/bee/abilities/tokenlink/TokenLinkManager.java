package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.utils.AdvancedModTransfer;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class TokenLinkManager implements Manager {

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        val user = event.getUser();
        val fb = event.getFlowerBlock();
        if (fb == null) return;

        new AdvancedModTransfer()
                .writeInt(fb.getX())
                .writeInt(fb.getY() + 1)
                .writeInt(fb.getZ())
                .send("bss:token_link", user);
    }

}
