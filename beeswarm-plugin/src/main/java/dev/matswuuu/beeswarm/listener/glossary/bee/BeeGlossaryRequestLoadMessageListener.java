package dev.matswuuu.beeswarm.listener.glossary.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.packet.glossary.BeeGlossaryRequestLoad;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGlossaryRequestLoadMessageListener
        implements MessageListener<BeeGlossaryRequestLoad> {

    EggManager eggManager;

    @Override
    public String getChannel() {
        return ModTransferChannel.GLOSSARY_BEE_REQUEST;
    }

    @Override
    public void onPacketReceived(BeeGlossaryRequestLoad packet) {
        var player = packet.getPlayer();
        var beeType = eggManager.getBeeType(packet.getBeeName());
        ModTransferManager.get().send(ModTransferChannel.GLOSSARY_BEE_LOAD, player, beeType);
    }

}
