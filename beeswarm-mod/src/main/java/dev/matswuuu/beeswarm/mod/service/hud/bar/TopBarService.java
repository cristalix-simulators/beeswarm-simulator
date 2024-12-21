package dev.matswuuu.beeswarm.mod.service.hud.bar;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.top.TopBar;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.A;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopBarService implements Manager {

    @Getter(AccessLevel.NONE)
    final TopBar topBar = new TopBar();

    double pollen;
    double honey;

    boolean wasCategoryOpened;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.OVERLAY_TOP_BAR_UPDATE,
                this::update
        );
        modTransferManager.registerChannel(
                "socials:state",
                this::move
        );
    }

    @Override
    public void initialize() {
        Overlay.add(topBar);
    }

    private void update(AdvancedByteBuf data) {
        honey = data.readDouble();
        topBar.getHoneyText()
                .setValue(String.format("\uE32B %s",
                        NumberFormatter.formatNumber(honey)
                ));

        pollen = data.readDouble();
        val capacity = data.readFloat();
        topBar.getPollenBar()
                .setProgress(pollen / capacity)
                .setText(String.format("\uE3C7 %s/%s",
                        NumberFormatter.formatNumber(pollen),
                        NumberFormatter.formatNumber(capacity)
                ));
    }

    private void move(AdvancedByteBuf data) {
        val opened = Enginex.getGameSettings().isSocialsCategoryOpened();
        if (wasCategoryOpened == opened) return;
        wasCategoryOpened = opened;

        SimpleAnimation.playOffset(
                topBar,
                opened ? new V3(0, 72) : new V3(0, 0),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        );
    }

}
