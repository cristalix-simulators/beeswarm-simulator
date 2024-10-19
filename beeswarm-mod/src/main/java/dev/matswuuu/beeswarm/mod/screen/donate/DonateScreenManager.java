package dev.matswuuu.beeswarm.mod.screen.donate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.DonateGroupReader;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.screen.donate.element.AbstractDonateElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateScreenManager implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(0, Keyboard.KEY_I, "beeswarm.hud.donate");

    Map<String, AbstractDonateElement> elements = new HashMap<>();
    DonateScreen donateScreen = new DonateScreen(getKey());

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.DONATE_SCREEN_LOAD,
                DonateGroup.class, this::load
        );
        modTransferManager.registerChannel(
                ModTransferChannel.DONATE_SCREEN_OPEN,
                this::open
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new DonateGroupReader());
    }

    private void load(Collection<DonateGroup> groups) {
        elements.clear();
        donateScreen.getScroll().clearChilds();

        for (val group : groups) {
            donateScreen.addGroup(group);
            for (val e : group.getElements())
                elements.put(e.getName(), e);
        }
    }

    private void open(AdvancedByteBuf data) {
        val balance = data.readInt();

        val map = data.readMap(String.class, boolean.class);
        for (val e : map.entrySet())
            elements.get(e.getKey()).setBought(e.getValue());

        donateScreen.open(balance);
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("donate", !elements.isEmpty());
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        donateScreen.setKey(newKey);
    }

}
