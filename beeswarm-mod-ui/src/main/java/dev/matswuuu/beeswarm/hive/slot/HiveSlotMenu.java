package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.glossary.GlossaryService;
import dev.matswuuu.beeswarm.hive.slot.modal.BeeFeedModal;
import dev.matswuuu.beeswarm.hive.slot.modal.JellyModal;
import dev.matswuuu.beeswarm.payload.hive.jelly.RequestLoadJellyModalPayload;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.*;
import dev.matswuuu.sprukkit.mod.addons.particle.SphereParticleZone;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.color.util.ColorUtil;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.values.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class HiveSlotMenu extends GuiScreenResize<HorizontalLayout> implements TutorialMenu {

    private static final Map<Rarity, Integer> PARTICLE_MAP = new EnumMap<>(Rarity.class);
    private static final Map<Rarity, Color[]> COLOR_MAP = new EnumMap<>(Rarity.class);

    private static final ItemStack EMPTY_SLOT = ItemBuilder.builder(Items.CLAY_BALL)
            .tagInfo("beeswarm", "basic-hive-slot")
            .get();
    private static final DecimalFormat BOND_FORMAT = new DecimalFormat("#,###");

    @Getter
    final BeeFeedModal feedModal = new BeeFeedModal(this);
    @Getter
    final JellyModal jellyModal = new JellyModal(this);
    final ConfirmationModal eggModal = new ConfirmationModal(this);
    final TutorialSequence tutorialSequence = new TutorialSequence(getTutorialId());

    Text emptyText;
    HorizontalScrollView<HorizontalLayout> itemScroll;

    int beeIndex;
    BeeData beeData;
    BeeTypeData beeTypeData;

    double animationStep;

    static {
        PARTICLE_MAP.put(Rarity.COMMON, 30);
        PARTICLE_MAP.put(Rarity.RARE, 35);
        PARTICLE_MAP.put(Rarity.EPIC, 40);
        PARTICLE_MAP.put(Rarity.LEGENDARY, 50);
        PARTICLE_MAP.put(Rarity.MYTHIC, 60);
        PARTICLE_MAP.put(Rarity.EVENT, 70);
        PARTICLE_MAP.put(Rarity.SECRET, 80);

        COLOR_MAP.put(Rarity.COMMON, new Color[]{Palette.GREY, Palette.BLACK});
        COLOR_MAP.put(Rarity.RARE, new Color[]{Palette.GREY_LIGHT, Palette.GREY, Palette.GREY_MIDDLE, Palette.GREY_DARK});
        COLOR_MAP.put(Rarity.EPIC, new Color[]{Palette.YELLOW_LIGHT, Palette.YELLOW, Palette.YELLOW_MIDDLE, Palette.YELLOW_DARK});
        COLOR_MAP.put(Rarity.LEGENDARY, new Color[]{Palette.CYAN_LIGHT, Palette.CYAN, Palette.CYAN_MIDDLE, Palette.CYAN_DARK});
        COLOR_MAP.put(Rarity.MYTHIC, new Color[]{Palette.PURPLE_LIGHT, Palette.PURPLE, Palette.PURPLE_MIDDLE, Palette.PURPLE_DARK});
        COLOR_MAP.put(Rarity.EVENT, new Color[]{Palette.GREEN_LIGHT, Palette.GREEN, Palette.GREEN_MIDDLE, Palette.GREEN_DARK});
        COLOR_MAP.put(Rarity.SECRET, new Color[]{Palette.BLUE_LIGHT, Palette.BLUE, Palette.BLUE_MIDDLE, Palette.BLUE_DARK});
    }

    public HiveSlotMenu() {
        super(new HorizontalLayout());

        getRootElement().setSpacing(28);
        setModalAlpha(0.62);
        setOpenAnimation(true);
        setCloseAnimation(true);
        addModal(feedModal);
        addModal(jellyModal);
        addModal(eggModal);
        init();
    }

    private static int getParticles(Rarity rarity) {
        return PARTICLE_MAP.getOrDefault(rarity, 25);
    }

    private static Color[] getColors(Rarity rarity) {
        return COLOR_MAP.getOrDefault(rarity,
                new Color[]{Palette.PURPLE_LIGHT, Palette.PURPLE, Palette.PURPLE_MIDDLE, Palette.PURPLE_DARK});
    }

    private static <T> T getOrDefault(Object check, Supplier<T> supplier, T defaultValue) {
        return check == null ? defaultValue : supplier.get();
    }

    private static String formatUpgradeValue(BeeData beeData, int value,
                                             double percent, double giftedPercent) {
        val level = beeData.getLevel();
        val gifted = beeData.isGifted();
        val current = BeeUtil.getAmount(level, gifted, value, percent, giftedPercent);
        val next = BeeUtil.getAmount(level + 1, gifted, value, percent, giftedPercent);
        return String.format("§7num(%s) §r\uE430 §anum(%s)", current, next);
    }

    @Override
    public String getTutorialId() {
        return TutorialId.BEE;
    }

    @Override
    public TutorialSequence getTutorialSequence() {
        return tutorialSequence;
    }

    @Override
    public void open() {
        super.open();
        if (tryOpenTutorial()) {
            tutorialSequence.next();
        }
    }

    @Override
    public boolean mouseClick(InteractionManager interactionManager, int mouse) {
        onMouseClick();
        return super.mouseClick(interactionManager, mouse);
    }

    private Container setupItemRender() {
        val itemStack = getOrDefault(beeTypeData, () -> {
            val url = String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, beeTypeData.getName());
            return SkullUtil.createSkullWithSkin(url);
        }, EMPTY_SLOT);
        val rarity = getOrDefault(beeTypeData, () -> beeTypeData.getRarity(), null);
        val particleData = ParticleData.builder()
                .size(new StableDoubleValue(5))
                .sizeCurve(
                        Curve.builder()
                                .addPoint(0, 0.3)
                                .addPoint(0.2, 1)
                                .addPoint(1, 0)
                                .build()
                )
                .velocity(new RandomDoubleValue(-5, 5))
                .color(new RandomPatternColorValue(getColors(rarity)))
                .lifeTicks(new RandomIntValue(35, 45))
                .build();

        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(250, 250))
                .setOriginAndAlign(Relative.CENTER);
        val particleSystem = new ParticleSystem()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemRender);
        particleSystem.spawnParticleRepeat(particleData, SphereParticleZone.createXY(5), new V3(), getParticles(rarity), 20);

        val beeContainer = new Container()
                .setSizeX(350)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(particleSystem);
        itemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            beeContainer.setPosY(Math.sin(animationStep / 3) * 0.2 * 116);
        });

        return beeContainer;
    }

    private CarvedRectangle getCharacteristicElement(String text, Object value,
                                                     int index, int lastIndex) {
        val leftText = new Text(text)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new Text(String.valueOf(value));
        rightText.setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(rightText));

        Boolean[] corners;
        if (index == 0) corners = new Boolean[]{true, true, false, false};
        else if (index == lastIndex) corners = new Boolean[]{false, false, true, true};
        else corners = new Boolean[]{false, false, false, false};

        return new CarvedRectangle()
                .setCarveCorners(corners)
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(406, 32))
                .addChild(leftText, rightText);
    }

    private Text getBeeNameText() {
        val localizedName = getOrDefault(beeTypeData, () -> beeTypeData.getLocalizedName(), "???");
        val rarity = getOrDefault(beeTypeData, () -> beeTypeData.getRarity(), null);

        val beeRarityColor = getColors(rarity)[0];
        val beeNameText = new Text(localizedName)
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.32)
                .setColor(beeRarityColor)
                .setTooltip(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_OPEN_IN_GLOSSARY);

        if (beeData != null) {
            beeNameText.registerEvent(HoverEvent.class, event -> {
                val isHover = event.isHover();
                beeNameText.setUnderlined(isHover);

                if (isHover) {
                    SimpleAnimation.playColor(beeNameText, ColorUtil.darken(beeRarityColor, 30),
                            Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
                } else {
                    Animation.stop(beeNameText, "simple_color");
                    beeNameText.setColor(beeRarityColor);
                }
            });
            beeNameText.registerEvent(MouseLeftReleaseEvent.class, event -> {
                SimpleAnimation.playColor(beeNameText, ColorUtil.darken(beeRarityColor, 50),
                        Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
                BeanInjector.getInstance().get(GlossaryService.class).open("bee", beeData.getName());
            });
        }

        return beeNameText;
    }

    private VerticalLayout getLevelLayout() {
        val bond = getOrDefault(beeData, () -> beeData.getBond(), 0L);
        val nextBond = getOrDefault(beeData, () -> BeeUtil.getNextBond(bond), 0L);
        val level = getOrDefault(beeData, () -> beeData.getLevel(), 0);
        val nextLevel = getOrDefault(beeData, () -> BeeUtil.getBeeLevel(nextBond), 0);

        val levelText = new Text(I18n.of(I18N.BEESWARM_BEE_LEVEL, level))
                .setOriginAndAlign(Relative.LEFT);

        val b = Objects.equals(level, nextLevel) ?
                "MAX" :
                String.format("%s/%s", NumberFormatter.formatNumber(bond), NumberFormatter.formatNumber(nextBond));
        val bondText = new Text(b)
                .setAutoSkip(10)
                .setOriginAndAlign(Relative.RIGHT);
        val textContainer = new Container()
                .setSize(new V3(406, levelText.getSize().getY()))
                .addChild(levelText, bondText);
        val progressBar = new ProgressBar((double) bond / nextBond)
                .setCarveSize(2)
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(406, 10))
                .setOriginAndAlign(Relative.TOP_LEFT);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(textContainer, progressBar)
                .setTooltip(String.format("%s/%s", BOND_FORMAT.format(bond), BOND_FORMAT.format(nextBond)));
    }

    private VerticalLayout getCharacteristicLayout() {
        val characteristics = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_BEE_HIVE_COLOR,
                getOrDefault(beeData, () -> beeTypeData.getColor().getLocalizedName(), "?"),
                I18N.BEESWARM_BEE_HIVE_RARITY,
                getOrDefault(beeData, () -> beeTypeData.getRarity().getLocalizedName(), "?"),
                I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT,
                getOrDefault(beeData, () -> formatUpgradeValue(beeData, beeTypeData.getGatherAmount(), BeeUtil.GATHER, BeeUtil.GATHER_GIFTED), "?"),
                I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT,
                getOrDefault(beeData, () -> formatUpgradeValue(beeData, beeTypeData.getProductionAmount(), BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED), "?"),
                I18N.BEESWARM_BEE_HIVE_DAMAGE,
                getOrDefault(beeData, () -> formatUpgradeValue(beeData, beeTypeData.getDamage(), BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED), "?"),
                I18N.BEESWARM_BEE_HIVE_SPEED,
                getOrDefault(beeData, () -> formatUpgradeValue(beeData, beeTypeData.getSpeed(), BeeUtil.SPEED, BeeUtil.SPEED_GIFTED), "?"),
                I18N.BEESWARM_BEE_HIVE_GIFTED,
                getOrDefault(beeData, () -> beeData.isGifted() ?
                        I18N.BEESWARM_UTIL_YES_FIRST_CAPITAL_LETTER : I18N.BEESWARM_UTIL_NO_FIRST_CAPITAL_LETTER, "?")
        );
        val characteristicsLayout = new VerticalLayout()
                .setOutlineColor(Palette.GREY_28)
                .addChild();
        var index = 0;
        val lastIndex = characteristics.size() - 1;
        for (val e : characteristics.entrySet()) {
            val element = getCharacteristicElement(e.getKey(), e.getValue(), index++, lastIndex);
            characteristicsLayout.addChild(element);
        }

        return characteristicsLayout;
    }

    private VerticalLayout setupBeeInfo() {
        val beeNameText = getBeeNameText();
        val levelLayout = getLevelLayout();
        val characteristicsLayout = getCharacteristicLayout();
        return new VerticalLayout()
                .setInset(14)
                .setSpacing(18)
                .setColor(Palette.GREY_DARK_62)
                .addChild(beeNameText, levelLayout, characteristicsLayout);
    }

    private CarvedRectangle setupItemScroll() {
        emptyText = new Text(I18N.BEESWARM_INVENTORY_EMPTY)
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        itemScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setSize(new V3(406, 64))
                .setPos(new V3(14, 14))
                .setColor(Palette.GREY_DARK_62);
        itemScroll.getLayout()
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        return new CarvedRectangle()
                .setSize(new V3(406 + 28, 14 + 64 + 10 + 4 + 14))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(emptyText, itemScroll);
    }

    private <T extends AbstractItem & Inventoriable> void setItems(List<T> items, double scrollProgress) {
        emptyText.setEnabled(items.isEmpty());
        itemScroll.clearChildren();
        for (val item : items) {
            val element = new HiveSlotItemElement(item);
            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                val itemName = item.getName();
                switch (item.getCategory()) {
                    case EGG:
                        eggModal.open(I18N.BEESWARM_HIVE_SLOT_MENU_EGG_MODAL, () -> {
                            ModTransferManager.get().send(
                                    MessageChannel.HIVE_SLOT_ITEM_USE, beeIndex, itemName, 1L);
                        });
                        break;
                    case OTHER:
                        val payload = new RequestLoadJellyModalPayload(beeIndex, itemName);
                        MessageService.get().sendJson(MessageChannel.HIVE_SLOT_JELLY_MODAL_REQUEST, payload);
                        break;
                    case TREAT:
                        ModTransferManager.get().send(MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST, beeIndex, itemName);
                        break;
                }
            });

            itemScroll.addChild(element);
        }
        itemScroll.setScrollProgress(scrollProgress);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem & Inventoriable> void update(int beeIndex,
                                                                BeeData beeData,
                                                                BeeTypeData beeTypeData,
                                                                List<?> items) {
        this.beeIndex = beeIndex;
        this.beeData = beeData;
        this.beeTypeData = beeTypeData;

        val scrollProgress = itemScroll == null ? 0 : itemScroll.getScrollProgress();

        val beeInfoLayout = setupBeeInfo();
        val itemScroll = setupItemScroll();
        val itemScrollTutorial = new TutorialHintElement(itemScroll)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_HINT_ITEM_SCROLL)
                .setTextOriginAndAlign(Relative.TOP, Relative.BOTTOM);
        val beeInfoTutorial = new TutorialHintElement(beeInfoLayout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_HINT_STATS)
                .setTextOriginAndAlign(Relative.LEFT, Relative.RIGHT);
        tutorialSequence.addHint(itemScrollTutorial, beeInfoTutorial);

        val rightBlock = new VerticalLayout()
                .setSpacing(14)
                .addChild(beeInfoTutorial, itemScrollTutorial);
        val leftBlock = setupItemRender()
                .setSizeY(rightBlock.getSize().getY());

        setItems((List<T>) items, scrollProgress);
        getRootElement()
                .clearChildren()
                .addChild(leftBlock, rightBlock);
    }

}
