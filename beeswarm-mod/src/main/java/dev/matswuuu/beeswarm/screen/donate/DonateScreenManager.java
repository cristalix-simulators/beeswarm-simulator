package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.screen.donate.element.AbstractDonateElement;
import dev.matswuuu.beeswarm.screen.donate.element.LargeDonateElement;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateScreenManager implements Manager, HotBarBind {

    Map<String, AbstractDonateElement> elements = new HashMap<>();

    @NonFinal
    DonateScreen donateScreen;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:load-donate-screen",
                DonateScreen.class, this::load);
        modTransferManager.registerChannel("bss:open-donate-screen", this::open);
    }

    private void load(DonateScreen screen) {
        donateScreen = screen;

        for (val group : screen.getGroups()) {
            elements.putAll(group.getElements().stream()
                    .collect(Collectors.toMap(AbstractDonateElement::getName, e -> e)));
        }
    }

    private void open(AdvancedByteBuf data) {
        val map = data.readMap(String.class, Boolean.class);
        for (val e : map.entrySet())
            elements.get(e.getKey()).setBought(e.getValue());
        donateScreen.open();
    }

    @Override
    public BindElement getElement() {
        // todo: check path
        return new HotBarBindElement(getKey(), "I", "donate");
    }

    @Override
    public int getKey() {
        return donateScreen.getKey();
    }

    @Override
    public void onPress() {
        ModTransferManager.get().send("bss:update-donate");
    }

}
