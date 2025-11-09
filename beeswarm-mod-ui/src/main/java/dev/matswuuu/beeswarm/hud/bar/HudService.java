package dev.matswuuu.beeswarm.hud.bar;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.phenomenon.PhenomenonStartPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.i18n.I18n;
import org.lwjgl.input.Keyboard;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HudService implements Manager {

    TopBar topBar = new TopBar();
    HorizontalLayout phenomenonLayout;

    public HudService() {
        this.phenomenonLayout = new HorizontalLayout()
                .setSpacing(10);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.OVERLAY_TOP_BAR_UPDATE,
                this::update
        );
        modTransferManager.registerChannel(
                "w4:p8t",
                topBar::move
        );
    }

    @Override
    public void initialize() {
        val layout = new VerticalLayout()
                .setSpacing(24)
                .setOriginAndAlign(Relative.TOP)
                .addChild(topBar, phenomenonLayout);
        layout.registerEvent(PreRenderEvent.class, event -> {
            val key = Enginex.getGameSettings().getPlayerListShortcutKey();
            layout.setAlpha(Keyboard.isKeyDown(key) ? 0 : 1);
        });

        Overlay.add(layout);
    }

    private void update(AdvancedByteBuf data) {
        topBar.setLastHoney(topBar.getHoney());
        topBar.setLastPollen(topBar.getPollen());
        topBar.setHoney(data.readDouble());
        topBar.setPollen(data.readDouble());
        topBar.setCapacity(data.readFloat());
    }

    public void addPhenomenon(PhenomenonElement element) {
        phenomenonLayout.addChild(element);
    }

    public void removePhenomenon(String phenomenonId) {
        val element = phenomenonLayout.getElementById(phenomenonId);
        phenomenonLayout.removeChild(element);
    }

}
