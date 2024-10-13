package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.modal.AmountModal;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.Utils;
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

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotScreen extends GuiScreen {

    int index;
    Text emptyText;
    HorizontalScrollView<HorizontalLayout> itemScroll;
    ParticleSpawnTask particleSpawnTask;
    Container backgroundElement;
    ConfirmationModal confirmationModal = new ConfirmationModal();
    AmountModal amountModal = new AmountModal();
    JellyModal jellyModal;

    @NonFinal
    double animationStep;

    public HiveSlotScreen(int index, BeeRarity beeRarity, ItemStack item, String localizedName,
                          int level, long bond, long nextBond, List<Rectangle> descriptionElements) {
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
                .setSize(new V3(250, 250))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(particleSystem, beeItemRender);
        beeItemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            beeContainer.setPosY(Math.sin(animationStep / 3) * 0.2 * 116 + 50);
        });

        val descriptionLayout = new VerticalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(ElementUtil.collectionToArray(descriptionElements));
        val descriptionCarved = new Mask()
                .setOutline(2)
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .setSize(descriptionLayout.getSize())
                .addChild(descriptionLayout);

        val layout = new VerticalLayout(14)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP)
                .addChild(
                        progressBarContainer(localizedName, level, bond, nextBond),
                        descriptionCarved
                );

        emptyText = new Text("beeswarm.inventory.empty")
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        itemScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setSize(new V3(406, 88))
                .setPos(new V3(0, 14))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setOriginAndAlign(Relative.TOP);
        itemScroll.getLayout()
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(430, 4))
                .setPos(new V3(-12, 1));

        val itemCarved = new CarvedRectangle()
                .setSize(new V3(430, 92))
                .setPos(new V3(0, 110))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(emptyText, itemScroll);

        var itemBackgroundElement = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(430, layout.getSize().getY() + 28))
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(layout, itemCarved);

        backgroundElement = new Container()
                .setSizeX(beeContainer.getSize().getX() + 80 + itemBackgroundElement.getSize().getX())
                .setSizeY(600)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(beeContainer, itemBackgroundElement);

        addChild(backgroundElement);
        addModal(confirmationModal);
        addModal(amountModal);
        addModal(jellyModal);
    }

    private Container progressBarContainer(String localizedName, int level,
                                           long bond, long nextBond) {
        val beeNameText = new Text(localizedName)
                .setScale(1.32)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val levelText = new Text(I18n.of("beeswarm.bee.level", level))
                .setPos(new V3(0, 36))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val bondText = new Text(Utils.formatNumber(bond) + "/" + Utils.formatNumber(nextBond))
                .setPos(new V3(0, 36))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val progressBar = new ProgressBar((double) bond / nextBond)
                .setOutline(0)
                .setCarveSize(2)
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(406, 6))
                .setPos(new V3(0, 64))
                .setOriginAndAlign(Relative.TOP_LEFT);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);

        return new Container()
                .setSize(new V3(406, beeNameText.getSize().getY() + 64))
                .addChild(beeNameText, levelText, bondText, progressBar);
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
                        ModTransferManager.get().send(
                                ModTransferChannel.HIVE_SLOT_ITEM_USE, beeIndex, itemName, 1L);
                        close();
                    });
                    break;
                case JELLY:
                    jellyModal.open(itemName, amount, itemName.contains("star"));
                    break;
                case TREAT:
                    amountModal.open(amount, input -> {
                        ModTransferManager.get().send(
                                ModTransferChannel.HIVE_SLOT_ITEM_USE, beeIndex, itemName, input);
                        close();
                    });
                    break;
            }
        });

        return carved;
    }

    public void open(List<InventoryItem> items) {
        emptyText.setEnabled(items.isEmpty());
        for (val i : items)
            itemScroll.addChild(createItemRect(i, index));

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) -> {
                particleSpawnTask.cancel();
                backgroundElement.setScale(1 - progress);
            }).onComplete(e -> super.close());
        }
    }

}
