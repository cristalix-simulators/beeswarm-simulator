package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.I18N;
import net.md_5.bungee.api.chat.*;
import ru.cristalix.wada.Wada;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ChatFormatter {

    ChatFormatter REALM_FORMATTER = (_, metadata) -> {
        var realmId = (int) metadata.get(ChatConstant.REALM);
        return new ComponentBuilder(new TextComponent(" §8[#%s]".formatted(realmId)))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new BaseComponent[]{new TranslatableComponent(I18N.BEESWARM_CHAT_REALM)}))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/realm " + realmId))
                .create();
    };
    ChatFormatter VIP_FORMATTER = (_, metadata) -> {
        var vip = (boolean) metadata.get(ChatConstant.VIP);
        if (!vip) {
            return new BaseComponent[0];
        } else {
            return new ComponentBuilder(new TextComponent("\uE36A "))
                    .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                            new BaseComponent[]{new TranslatableComponent(I18N.BEESWARM_CHAT_VIP)}))
                    .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/donate"))
                    .create();
        }
    };

    BaseComponent[] format(UUID playerId, Map<String, Object> metadata);

    default CompletableFuture<BaseComponent[]> apply(UUID playerId, Map<String, Object> metadata) {
        return CompletableFuture.completedFuture(format(playerId, metadata));
    }

}
