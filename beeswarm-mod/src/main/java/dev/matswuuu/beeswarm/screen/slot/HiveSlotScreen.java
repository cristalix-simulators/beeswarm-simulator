package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.element.modal.AmountModal;
import dev.matswuuu.beeswarm.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.item.InventoryItem;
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
public class HiveSlotScreen extends GuiScreen {

    int index;
    HorizontalScrollView<HorizontalLayout> itemScroll;
    ParticleSpawnTask particleSpawnTask;
    CarvedRectangle backgroundElement;
    ConfirmationModal confirmationModal = new ConfirmationModal();
    AmountModal amountModal = new AmountModal();
    JellyModal jellyModal;

    @NonFinal
    double animationStep;

    public HiveSlotScreen(int index, BeeRarity beeRarity, ItemStack item, String localizedName,
                          int level, long bond, long nextBond, Map<String, Object> description) {
        this.index = index;
        this.jellyModal = new JellyModal(index);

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
        val particleSystem = new ParticleSystem()
                .setOriginAndAlign(Relative.CENTER);
        particleSpawnTask = particleSystem.spawnParticleRepeat(
                particleData, new CircleParticleZone(5), new V3(), beeRarity.getParticles(), 20);
        val beeItemRender = new ItemRender(item)
                .setSize(new V3(250, 250))
                .setOriginAndAlign(Relative.CENTER);
        val beeContainer = new Container()
                .setPos(new V3(-200, 100))
                .setSize(new V3(250, 250))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(particleSystem, beeItemRender);
        beeItemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            val y = Math.sin(animationStep / 3) * 0.2 * 116;
            beeContainer.setPosY(y);
        });

        val descriptionLayout = new VerticalLayout(0);
        var descriptionIndex = 1;
        for (val e : description.entrySet())
            descriptionLayout.addChild(createDescription(e, descriptionIndex++));

        val layout = new VerticalLayout(14)
                .setPos(new V3(0, 12))
                .setOriginAndAlign(Relative.TOP)
                .addChild(
                        progressBarContainer(localizedName, level, bond, nextBond),
                        descriptionLayout
                );

        itemScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setSize(new V3(406, 88))
                .setPos(new V3(0, 12))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setOriginAndAlign(Relative.TOP);
        itemScroll.getLayout()
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setPos(new V3(0, 1));
        val itemBackgroundElement = new CarvedRectangle()
                .setSize(new V3(430, 88))
                .setPos(new V3(0, 110))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemScroll);

        backgroundElement = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(430, layout.getSize().getY() + 24))
                .setPos(new V3(200, 0))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, itemBackgroundElement);

        addChild(beeContainer, backgroundElement);
        addModal(confirmationModal);
        addModal(amountModal);
        addModal(jellyModal);
    }

    private Container progressBarContainer(String localizedName, int level,
                                           long bond, long nextBond) {
        val beeNameText = new Text(localizedName)
                .setScale(new V3(1.32, 1.32))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val levelText = new Text(I18n.of("beeswarm.bee.level", level))
                .setPos(new V3(0, 48))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val bondText = new Text(Utils.formatNumber(bond) + "/" + Utils.formatNumber(nextBond))
                .setPos(new V3(0, 48))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val progressBar = new ProgressBar((double) bond / nextBond)
                .setOutline(0)
                .setCarveSize(0)
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(406, 8))
                .setPos(new V3(0, 72))
                .setOriginAndAlign(Relative.TOP_LEFT);
        progressBar.getBar().setOutline(0);

        return new Container()
                .setSize(new V3(406, beeNameText.getSize().getY() + 72))
                .addChild(beeNameText, levelText, bondText, progressBar);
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

    private CarvedRectangle createItemRect(InventoryItem item, int beeIndex) {
        val image = new Image(item.getName())
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER)
                .setInteractive(false);
        val carved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 1))
                .addChild(image);

        val tooltip = item.getTooltip();
        carved.registerEvent(PreRenderEvent.class, event -> {
            if (carved.isHover() && !Animation.hasAnimation(backgroundElement, "open-close"))
                tooltip.render();
        });

        carved.registerEvent(HoverEvent.class, event -> {
            Animation.stop(image, "scale");
            if (event.isHover()) {
                carved.smoothChangeColor(Palette.GREY_MIDDLE.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> {
                    val scale = 1 + 0.04 * progress;
                    image.setScale(new V3(scale, scale));
                });
            } else {
                carved.smoothChangeColor(Palette.GREY_DARK.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> {
                    val scale = 1 + 0.04 * (1 - progress);
                    image.setScale(new V3(scale, scale));
                });
            }
        });

        carved.registerEvent(MouseLeftClickEvent.class, event -> {
            val itemName = item.getName();
            val amount = item.getAmount();

            switch (item.getType()) {
                case EGG:
                    confirmationModal.open("beeswarm.inventory.use2", () -> {
                        ModTransferManager.get().send("bss:slot_item_use", beeIndex, itemName, 1L);
                        close();
                    });
                    break;
                case JELLY:
                    jellyModal.open(itemName, amount, itemName.contains("star"));
                    break;
                case TREAT:
                    amountModal.open(amount, input -> {
                        ModTransferManager.get().send("bss:slot_item_use", beeIndex, itemName, input);
                        close();
                    });
                    break;
            }
        });

        return carved;
    }

    public void open(List<InventoryItem> items) {
        for (val i : items)
            itemScroll.addChild(createItemRect(i, index));

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) -> {
                particleSpawnTask.cancel();
                backgroundElement.setAlpha(1 - progress);
            }).onComplete(e -> super.close());
        }
    }

}
