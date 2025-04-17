package dev.matswuuu.beeswarm.glossary.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.GlossaryService;
import dev.matswuuu.beeswarm.glossary.message.GlossaryLoadMessage;
import dev.matswuuu.beeswarm.glossary.message.GlossaryPreloadMessage;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerGlossaryLoadMessageListener
        implements MessageListener<GlossaryLoadMessage> {

    GlossaryService glossaryService;

    @Override
    public String getChannel() {
        return MessageChannel.GLOSSARY_LOAD_REQUEST;
    }

    @Override
    public void onPacketReceived(GlossaryLoadMessage packet) {
        var player = packet.getPlayer();
        var page = packet.getPage();
        var key = packet.getKey();
        glossaryService.load(player, page, key);
    }

}
