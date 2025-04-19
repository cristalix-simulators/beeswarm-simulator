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
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.i18n.I18n;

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

        topBar.registerEvent(PreTickEvent.class, event -> {
            updateHoney();
            updatePollen();
        });
    }

    private void updateHoney() {
        val text = honey > lastHoney && lastHoney != -1 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY_PER_SECOND, honey, honey - lastHoney) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY, honey);
        topBar.getHoneyText().setValue(text);
        lastHoney = honey;
    }

    private void updatePollen() {
        val text = pollen > lastPollen && lastPollen != -1 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN_PER_SECOND, pollen, capacity, pollen - lastPollen) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN, pollen, capacity);
        val pollenBar = topBar.getPollenBar()
                .setProgress(pollen / capacity)
                .setText(text);
        pollenBar.getBar().setColor(pollen >= capacity ? Palette.RED_LIGHT_62 : Palette.BLUE_LIGHT_62);;
        lastPollen = pollen;
    }

    private void update(AdvancedByteBuf data) {
        honey = data.readDouble();
        pollen = data.readDouble();
        capacity = data.readFloat();
    }

}
