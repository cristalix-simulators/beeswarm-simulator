package dev.matswuuu.beeswarm.chat.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.chat.ChatConstant;
import dev.matswuuu.beeswarm.chat.payload.MergeChatPayload;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.message.PayloadListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MergeChatPayloadListener implements PayloadListener<MergeChatPayload> {

    Wada wada;

    @Override
    public String getChannel() {
        return MessageChannel.CHAT_MERGE;
    }

    @Override
    public void onMessage(Player player, MergeChatPayload payload) {
        var multiChatManager = wada.getMultiChatManager();
        var merge = payload.isMerge();

        if (merge) {
            multiChatManager.removePlayerFromChats(player, ChatConstant.SYSTEM_CHAT);
        } else {
            multiChatManager.addPlayerToChats(player, ChatConstant.SYSTEM_CHAT);
        }
    }

}
