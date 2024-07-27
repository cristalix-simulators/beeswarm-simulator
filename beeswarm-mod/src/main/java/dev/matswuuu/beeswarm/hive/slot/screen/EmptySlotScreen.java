package dev.matswuuu.beeswarm.hive.slot.screen;

import dev.matswuuu.beeswarm.screen.inventory.InventoryItem;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSpawnTask;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.RandomPatternColorValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.CircleParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmptySlotScreen extends GuiScreen {

    CarvedRectangle backgroundElement;
    ParticleSystem particleSystem ;
    ParticleSpawnTask particleSpawnTask;
    int index;

    public EmptySlotScreen(int index, ItemStack texture, BeeRarity beeRarity) {
        backgroundElement = new CarvedRectangle()
                .setPos(new V3(0, 150))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER);

        val itemRender = new ItemRender(texture)
                .setSize(new V3(220, 220))
                .setOriginAndAlign(Relative.CENTER);

        particleSystem = new ParticleSystem()
                .setScale(new V3(1.5, 1.5))
                .setPos(new V3(0, -180))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemRender);

        val particleData = ParticleData.builder()
                .size(new StableDoubleValue(5))
                .color(new RandomPatternColorValue(beeRarity.getColors()))
                .velocityX(new RandomDoubleValue(-5, 5))
                .velocityY(new RandomDoubleValue(-5, 5))
                .velocityZ(new RandomDoubleValue(-5, 5))
                .sizeCurve(Curve.builder()
                        .addPoint(0, 0.3)
                        .addPoint(0.2, 1)
                        .addPoint(1, 0)
                        .build())
                .lifeTicks(new RandomIntValue(35, 45))
                .build();
        particleSpawnTask = particleSystem.spawnParticleRepeat(
                particleData, new CircleParticleZone(5), new V3(), beeRarity.getParticles(), 20);

        this.index = index;

        addChild(particleSystem, backgroundElement);
    }

    public void open(List<InventoryItem> items) {
        val empty = items.isEmpty();

        val layout = new HorizontalLayout(14);
        val scrollView = new HorizontalScrollView<HorizontalLayout>()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout);

        if (!items.isEmpty()) {
            val itemSize = items.size();
//            val newX = itemSize > 3 ? 380 : itemSize * 90 + 20;
            val newX = itemSize * 94 + 14;
            backgroundElement.setSize(new V3(newX, 100));
            scrollView.setSize(new V3(newX - 28, 80));

            for (val i : items)
                layout.addChild(createItemRect(i, index));
        }

        backgroundElement.addChild(scrollView).setEnabled(!empty);

        super.open();
    }

    private CarvedRectangle createItemRect(InventoryItem item, int index) {
        val tooltipData = TooltipData.builder()
                .title(item.getLocalizedName())
                .linesArray(item.getDescription(), "\n", "beeswarm.inventory.use")
                .autoSkip(400)
                .build();
        val image = new Image(item.getName())
                .setSize(new V3(65, 65))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip(tooltipData);
        val carved = new CarvedRectangle()
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(80, 80))
                .addChild(image);

        Consumer<HoverEvent> hoverConsumer = (event) -> {
            val color = event.isHover() ? Palette.WHITE : Palette.GREY_MIDDLE;
            carved.setOutlineColor(color.alpha(0.62));
        };
        carved.registerEvent(HoverEvent.class, hoverConsumer);
        image.registerEvent(HoverEvent.class, hoverConsumer);

        image.registerEvent(MouseLeftClickEvent.class, event -> {
            close();
            ModTransferManager.get().send("bss:slot_item_use", index, item.getName(), 1);
        });

        return carved;
    }

    @Override
    public void close() {
        particleSpawnTask.cancel();

        val clip = Animation.play(backgroundElement, "close", 0.15, (e, progress) -> {
            double alpha = 1 - progress;
            double scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
            particleSystem.setAlpha(alpha);
        });

        clip.onComplete(element -> super.close());
    }

}
