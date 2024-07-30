package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.element.InputConfirmRectangle;
import dev.matswuuu.beeswarm.event.element.InputConfirmEvent;
import dev.matswuuu.beeswarm.screen.inventory.InventoryItem;
import dev.matswuuu.beeswarm.utils.Utils;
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
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeSlotScreen extends GuiScreen {

    int index;
    CarvedRectangle backgroundElement;
    CarvedRectangle inputRectangle;
    ParticleSystem particleSystem;
    ParticleSpawnTask particleSpawnTask;

    @NonFinal
    CarvedRectangle lastSelected;
    @NonFinal
    double animationStep;

    public BeeSlotScreen(int index, String rarity, ItemStack item, String localizedName,
                         int level, long bond, long nextBond, Map<String, Object> description) {
        this.index = index;

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(460, 100))
                .setPos(new V3(250, 120))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER);
        inputRectangle = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.2))
                .setSize(new V3(320, 35))
                .setPos(new V3(0, 100))
                .setOriginAndAlign(Relative.BOTTOM)
                .setEnabled(false);
        particleSystem = new ParticleSystem()
                .setScale(new V3(1.6, 1.6))
                .setPos(new V3(-200, 0))
                .setOriginAndAlign(Relative.CENTER);

        val beeRarity = BeeRarity.valueOf(rarity);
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

        val beeNameText = new Text(localizedName)
                .setScale(new V3(1.32, 1.32))
                .setPos(new V3(0, -64))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val levelText = new Text(I18n.of("beeswarm.bee.level", level))
                .setPos(new V3(0, -24))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val bondText = new Text("§8" + Utils.formatNumber(bond) + "/" + Utils.formatNumber(nextBond))
                .setPos(new V3(0, -24))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val progressBar = new ProgressBar((double) bond / nextBond)
                .setOutline(0)
                .setCarveSize(0)
                .setScale(new V3(1.16, 1.16))
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(400, 8))
                .setPos(new V3(0, -190))
                .setOriginAndAlign(Relative.TOP)
                .addChild(beeNameText, levelText, bondText);
        progressBar.getBar().setOutline(0);

        val descriptionLayout = new VerticalLayout(0)
                .setScale(new V3(1.16, 1.16))
                .setPos(new V3(0, -160))
                .setOriginAndAlign(Relative.TOP);

        var descriptionIndex = 1;
        for (val e : description.entrySet())
            descriptionLayout.addChild(createDescription(e, descriptionIndex++));

        val beeItemRender = new ItemRender(item)
                .setSize(new V3(250, 250))
                .setPos(new V3(-440, 0))
                .setOriginAndAlign(Relative.CENTER);
        beeItemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            beeItemRender.setPosY(Math.sin(animationStep / 3) * 0.2 * 100 - 120);
        });

        backgroundElement.addChild(beeItemRender, progressBar, descriptionLayout, inputRectangle);

        registerEvent(MouseLeftClickEvent.class, event -> closeInput());
        addChild(particleSystem, backgroundElement);
    }

    private CarvedRectangle createItemRect(InventoryItem item, int beeIndex) {
//        val tooltipData = TooltipData.builder()
//                .title(item.getLocalizedName())
//                .linesArray(item.getDescription(), "\n", "beeswarm.inventory.use")
//                .autoSkip(400)
//                .build();

        val image = new Image(item.getName())
                .setSize(new V3(65, 65))
                .setOriginAndAlign(Relative.CENTER);
//                .setTooltip(tooltipData);

        val carved = new CarvedRectangle(4, 0)
                .setOutlineColor(Palette.GREY_LIGHT)
                .setColor(Palette.BLACK.alpha(0.3))
                .setSize(new V3(80, 80))
                .addChild(image);

        image.registerEvent(HoverEvent.class, event -> {
            if (lastSelected == null)
                carved.setOutline(event.isHover() ? 2 : 0);
        });
        image.registerEvent(MouseLeftClickEvent.class, event -> {
            val itemName = item.getName();
            val amount = item.getAmount();

            switch (item.getType()) {
                case EGG:
                    close();
                    ModTransferManager.get().send("bss:slot_item_use", beeIndex, itemName, 1);
                    break;
                case JELLY:
                    new JellyScreen().open(amount, itemName, beeIndex, itemName.contains("star"));
                    break;
                case TREAT:
                    if (lastSelected == carved) {
                        closeInput();
                        lastSelected = null;
                    } else if (lastSelected == null) {
                        lastSelected = carved;
                        openInput(amount, itemName, beeIndex);
                    } else {
                        inputRectangle.setEnabled(false);
                        lastSelected.setOutline(0);

                        lastSelected = carved;
                        openInput(amount, itemName, beeIndex);
                    }
                    break;
            }
        });

        return carved;
    }

    private Rectangle createDescription(Map.Entry<String, Object> entry, int index) {
        val leftText = new Text(entry.getKey())
                .setPos(new V3(6, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new Text(String.valueOf(entry.getValue()))
                .setPos(new V3(-6, 0))
                .setOriginAndAlign(Relative.RIGHT);

        return new Rectangle()
                .setColor((index % 2 == 0 ? Palette.GREY_MIDDLE : Palette.GREY_DARK).alpha(0.62))
                .setSize(new V3(406, 28))
                .addChild(leftText, rightText);
    }

    private void openInput(int total, String itemName, int beeIndex) {
        lastSelected.setOutline(2);
        val state = inputRectangle.setEnabled(!inputRectangle.isEnabled()).isEnabled();

        if (!state) {
            closeInput();
            return;
        }

        val inputConfirmRectangle = new InputConfirmRectangle(total)
                .setOriginAndAlign(Relative.CENTER);
        inputConfirmRectangle.registerEvent(InputConfirmEvent.class, event -> {
            ModTransferManager.get().send("bss:slot_item_use", beeIndex, itemName, event.getAmount());
            close();
        });

        inputRectangle.clearChilds();
        inputRectangle.addChild(inputConfirmRectangle);

        Animation.play(inputRectangle, "show", 0.2, (e1, progress) -> {
            val scale = 0.75 + 0.25 * progress;
            e1.setAlpha(progress).getScale().set(scale);
        });
    }

    private void closeInput() {
        lastSelected.setOutline(0);

        val clip = Animation.play(inputRectangle, "close", 0.15, (e1, progress) -> {
            double alpha = 1 - progress;
            double scale = 1 - 0.3 * progress;
            e1.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> inputRectangle.setEnabled(false));
    }

    public void open(List<InventoryItem> items) {
        super.open();

        val itemLayout = new HorizontalLayout(10);
        for (val i : items)
            itemLayout.addChild(createItemRect(i, index));
        val scrollView = (HorizontalScrollView<?>) new HorizontalScrollView<>()
                .setSize(new V3(430, 100))
                .setPos(new V3(0, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemLayout);

        backgroundElement.addChild(scrollView);

        Animation.play(backgroundElement, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;
            e.setAlpha(progress).getScale().set(scale);
            particleSystem.setAlpha(progress);
        });
    }

    @Override
    public void close() {
        particleSpawnTask.cancel();

        val clip = Animation.play(backgroundElement, "close", 0.1, (e, progress) -> {
            double alpha = 1 - progress;
            double scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
            particleSystem.setAlpha(alpha);
        });

        clip.onComplete(element -> super.close());
    }

}
