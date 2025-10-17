package dev.matswuuu.beeswarm.glossary.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.GlossaryMenu;
import dev.matswuuu.beeswarm.glossary.payload.GlossaryPageRequestLoadPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryPageRequestLoadPayloadListener
        implements PayloadListener<GlossaryPageRequestLoadPayload> {

    GlossaryMenu glossaryMenu;

    @Override
    public String getChannel() {
        return MessageChannel.GLOSSARY_LOAD_REQUEST;
    }

    @Override
    public void onMessage(Player player, GlossaryPageRequestLoadPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var pageName = payload.getPageName();
        glossaryMenu.load(gamePlayer, pageName);
    }

}
