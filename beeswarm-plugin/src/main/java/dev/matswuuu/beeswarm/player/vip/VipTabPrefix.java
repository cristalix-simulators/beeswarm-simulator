package dev.matswuuu.beeswarm.player.vip;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import ru.cristalix.core.permissions.CustomProfile;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.tab.TabTextComponent;
import ru.cristalix.core.text.TextFormat;

import java.util.concurrent.CompletableFuture;

public class VipTabPrefix extends TabTextComponent {

    private static final BaseComponent[] COMPONENT = new ComponentBuilder("\uE36A")
            .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{new TextComponent("§6§lVIP")}))
            .create();

    public VipTabPrefix() {
        super(
                0,
                TextFormat.NONE,
                null,
                _ -> CompletableFuture.completedFuture(COMPONENT),
                (playerId) -> IPermissionService.get().getPermissionContext(playerId).thenApply(context -> {
                    var customProfile = context.getCustomProfile();
                    var tabPriority = context.getDisplayGroup().getPriority();
                    if (customProfile.getTabPriority() != 0) {
                        tabPriority = customProfile.getTabPriority();
                    }

                    return '\ufffe' - tabPriority;
                })
        );
    }

}