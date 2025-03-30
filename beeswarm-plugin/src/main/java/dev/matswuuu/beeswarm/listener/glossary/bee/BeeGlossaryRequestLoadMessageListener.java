package dev.matswuuu.beeswarm.listener.glossary.bee;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.packet.glossary.BeeGlossaryRequestLoad;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGlossaryRequestLoadMessageListener
        implements MessageListener<BeeGlossaryRequestLoad> {

    EggManager eggManager;

    @Override
    public String getChannel() {
        return MessageChannel.GLOSSARY_BEE_REQUEST;
    }

    @Override
    public void onPacketReceived(BeeGlossaryRequestLoad packet) {
        var player = packet.getPlayer();
        var beeType = eggManager.getBeeType(packet.getBeeName());
        ModTransferManager.get().send(MessageChannel.BEE_DATA_LOAD, player, beeType);
    }

}
