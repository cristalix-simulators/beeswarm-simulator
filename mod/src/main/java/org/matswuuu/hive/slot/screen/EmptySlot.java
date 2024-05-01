package org.matswuuu.hive.slot.screen;

import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSpawnTask;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.RandomPatternColorValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.CircleParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.Mod;
import org.matswuuu.inventory.InventoryItem;
import org.matswuuu.inventory.InventoryManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmptySlot extends GuiScreen {

    ParticleSystem particleSystem = createImageWithParticleSystem();
    HorizontalLayout layout = (HorizontalLayout) new HorizontalLayout(10)
            .setOriginAndAlign(Relative.TOP);
    HorizontalScrollView<?> scrollView = (HorizontalScrollView<?>) new HorizontalScrollView<>()
            .setPos(new V3(0, 10))
            .setColor(Palette.GREY_MIDDLE.alpha(0.5))
            .setOriginAndAlign(Relative.CENTER)
            .addChild(layout);
    AbstractElement bgRectangle = new CarvedRectangle(5, 2)
            .setPos(new V3(0, 150))
            .setColor(Palette.GREY_DARK.alpha(0.2))
            .setOriginAndAlign(Relative.CENTER)
            .addChild(scrollView);

    ParticleSpawnTask particleSpawnTask;

    public EmptySlot(InventoryManager inventoryManager, int index, String rarity) {
        val beeRarity = BeeRarity.valueOf(rarity);
        val items = inventoryManager.getItems(InventoryItem.Type.EGG);
        val empty = items.isEmpty();
        bgRectangle.setEnabled(!empty);

        if (!items.isEmpty()) {
            val itemSize = items.size();
            val newX = itemSize > 3 ? 380 : itemSize * 90 + 20;
            bgRectangle.setSize(new V3(newX, 100));
            scrollView.setSize(new V3(newX - 30, 100));

            for (val i : items)
                layout.addChild(createItemRect(i, index));
        }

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

        addChild(particleSystem, bgRectangle);
    }

    private ParticleSystem createImageWithParticleSystem() {
        val image = new Image("mcpatcher/cit/hive/screen/none.png")
                .setSize(new V3(200, 150))
                .setOriginAndAlign(Relative.CENTER);

        return (ParticleSystem) new ParticleSystem()
                .setScale(new V3(1.5, 1.5))
                .setPos(new V3(0, -180))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(image);
    }

    private AbstractElement createItemRect(InventoryItem item, int index) {
        val tooltipData = TooltipData.builder()
                .title(item.getLocalizedName())
                .linesArray("\uE001 §7использовать")
                .build();

        val image = (Image) new Image("mcpatcher/cit/" + item.getName() + ".png")
                .setSize(new V3(65, 65))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip(tooltipData);

        val carved = (CarvedRectangle) new CarvedRectangle(4, 0)
                .setOutlineColor(Palette.GREY_LIGHT)
                .setColor(Palette.BLACK.alpha(0.3))
                .setSize(new V3(80, 80))
                .addChild(image);

        image.onHover((e, state) -> carved.setOutline(state ? 2 : 0));
        image.onLeftClick(e -> {
            close();

            new ModTransfer()
                    .writeInt(index)
                    .writeString(item.getName())
                    .writeInt(1)
                    .send("bss:slot_item_use");
        });

        return carved;
    }

    public void open() {
        super.open();

        if (Mod.getInstance().isGuideEnabled()) {
            val arrow = new Text("\uE0BC")
                    .setScale(new V3(7, 7))
                    .setOriginAndAlign(Relative.LEFT);
            animateArrow(arrow);

            val information = new Text("Здесь Вы сможете взаимодействовать с Вашей будущей пчелой! Попробуйте вылупить ее, кликнув по яйцу!")
                    .setLineHeight(30)
                    .setAutoSkip(250)
                    .setScale(new V3(1.5, 1.5))
                    .setPos(new V3(-350, -200))
                    .setOriginAndAlign(Relative.LEFT);
            bgRectangle.addChild(arrow, information);

            Animation.play(bgRectangle, "show", 0.2, (e, progress) -> {
                val scale = 0.75 + 0.25 * progress;

                e.setAlpha(progress).getScale().set(scale);
                information.setAlpha(progress).getScale().set(scale);
                particleSystem.setAlpha(progress);
            });
        } else {
            Animation.play(bgRectangle, "show", 0.2, (e, progress) -> {
                val scale = 0.75 + 0.25 * progress;

                e.setAlpha(progress).getScale().set(scale);
                particleSystem.setAlpha(progress);
            });
        }
    }

    private void animateArrow(AbstractElement arrow) {
        Animation.play(arrow, "play", 1, (e, progress) ->
                e.getPos().setX(-250 * progress - 150)
        ).onComplete((element) ->
            Animation.play(arrow, "play", 1, (e, progress) ->
                    e.getPos().setX(-250 * MathUtil.moveTowards(1, 0, progress) - 150)
            ).onComplete((e) -> animateArrow(arrow))
        );
    }

    @Override
    public void close() {
        particleSpawnTask.cancel();

        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
            particleSystem.setAlpha(alpha);
        });

        clip.onComplete(element -> super.close());
    }

}
