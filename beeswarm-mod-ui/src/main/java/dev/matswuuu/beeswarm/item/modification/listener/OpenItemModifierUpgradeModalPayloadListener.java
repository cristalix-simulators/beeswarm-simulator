package dev.matswuuu.beeswarm.item.modification.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.modification.ItemModificationMenu;
import dev.matswuuu.beeswarm.payload.item.modifier.OpenItemModifierUpgradeModalPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenItemModifierUpgradeModalPayloadListener
        implements PayloadListener<OpenItemModifierUpgradeModalPayload> {

    @Override
    public Class<OpenItemModifierUpgradeModalPayload> getObjectType() {
        return OpenItemModifierUpgradeModalPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.OPEN_MODIFIER_UPGRADE_MODAL;
    }

    @Override
    public void onMessageReceived(OpenItemModifierUpgradeModalPayload payload) {
        val currentScreen = Enginex.getCurrentScreen();
        if (currentScreen instanceof ItemModificationMenu) {
            val itemModificationMenu = (ItemModificationMenu) currentScreen;
            itemModificationMenu.updateModifier(payload.getModifier());
            itemModificationMenu.getUpgradeModifierModal().load(payload);
        }
    }

}
