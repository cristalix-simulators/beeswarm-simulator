package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.token.UserCollectsTokenEvent;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class TokenLinkManager implements Listener {

    @EventHandler
    public void onPlayerCollectToken(UserCollectsTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        val user = event.getUser();
        val fb = event.getFlowerBlock();
        if (fb == null) return;

        new UserModTransfer()
                .writeInt(fb.getX())
                .writeInt(fb.getY() + 1)
                .writeInt(fb.getZ())
                .send("bss:token_link", user);
    }

}
