package dev.matswuuu.beeswarm.amulet.upgrade;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenAmuletUpgradeMenuPayloadListener
        implements PayloadListener<OpenUpgradeAmuletMenuPayload> {

    @Override
    public Class<OpenUpgradeAmuletMenuPayload> getObjectType() {
        return OpenUpgradeAmuletMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_UPGRADE_SCREEN_UPDATE;
    }

    @Override
    public void onMessageReceived(OpenUpgradeAmuletMenuPayload payload) {
        val screen = Enginex.getCurrentScreen();
        if (screen instanceof UpgradeAmuletMenu) {
            val menu = (UpgradeAmuletMenu) screen;
            menu.update(payload);
        } else {
            val menu = new UpgradeAmuletMenu(payload.getAmulets());
            menu.update(payload);
            menu.open();
        }
    }

}
