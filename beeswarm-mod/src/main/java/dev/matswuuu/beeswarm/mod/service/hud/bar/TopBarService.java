package dev.matswuuu.beeswarm.mod.service.hud.bar;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.hud.top.TopBar;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.i18n.I18n;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopBarService implements Manager {

    @Getter(AccessLevel.NONE)
    final TopBar topBar = new TopBar();

    double pollen;
    double honey;
    double capacity = 1;

    double lastHoney = -1;
    double lastPollen = -1;

    long nextUpdate;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.OVERLAY_TOP_BAR_UPDATE,
                this::update
        );
        modTransferManager.registerChannel(
                "w2:popupalert",
                topBar::move
        );
    }

    @Override
    public void initialize() {
        Overlay.add(topBar);

        Enginex.getTimerManager().every(3, self -> {
            lastHoney = honey;
            lastPollen = pollen;
        });
        topBar.registerEvent(PreTickEvent.class, event -> {
            updateHoney();
            updatePollen();
        });
    }

    private double getPerSecond(double last, double current) {
        if (last == -1) return 0;

        val now = System.currentTimeMillis();
        if (nextUpdate > now) return current - last;
        if (current > last) {
            nextUpdate = now + 2_000;
            return current - last;
        }

        return 0;
    }

    private void updateHoney() {
        val perSecond = getPerSecond(lastHoney, honey);
        val text = perSecond > 0 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY_PER_SECOND, honey, perSecond) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY, honey);

        topBar.getHoneyText().setValue(text);
    }

    private void updatePollen() {
        val perSecond = getPerSecond(lastPollen, pollen);
        val text = perSecond > 0 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN_PER_SECOND, pollen, capacity, pollen - lastPollen) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN, pollen, capacity);

        val pollenBar = topBar.getPollenBar()
                .setProgress(pollen / capacity)
                .setText(text);
        pollenBar.getBar().setColor(pollen >= capacity ? Palette.RED_LIGHT_62 : Palette.BLUE_LIGHT_62);;
    }

    private void update(AdvancedByteBuf data) {
        lastHoney = honey;
        lastPollen = pollen;

        honey = data.readDouble();
        pollen = data.readDouble();
        capacity = data.readFloat();
    }

}
