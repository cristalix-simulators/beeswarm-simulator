package dev.matswuuu.beeswarm.quest.daily;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.val;
import lombok.var;

public class DailyQuestMenu extends GuiScreenResize<VerticalLayout> {

    long nextUpdate;

    public DailyQuestMenu() {
        super(new VerticalLayout());

        getRootElement()
                .setSpacing(14);
        setOpenAnimation(true);
        setCloseAnimation(true);
    }

    private AbstractElement<?> getTitleElement() {
        val titleText = new Text("title")
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);
        val timeText = new Text()
                .setPos(new V3(-14, 0))
                .setOriginAndAlign(Relative.RIGHT);
        timeText.registerEvent(PreTickEvent.class, event -> {
//            val left = TimeFormatter.ofMilliseconds(nextUpdate - TimeUtil.millis())
//                    .with(TimeFormatter.TimeField.HOUR)
//                    .with(TimeFormatter.TimeField.MINUTE)
//                    .get("\uE0C4 ");
//            titleText.setValue(left);
        });

        val titleCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(576, 38))
                .addChild(titleText, timeText);

        val closeButton = new Button()
                .setButtonColor(ButtonColor.RED)
                .setText("\uE0EC")
                .setSize(new V3(38, 38));
        closeButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        return new HorizontalLayout()
                .setSpacing(8)
                .addChild(titleCarved, closeButton);
    }

    private AbstractElement<?> getRewardListElement() {
        val xpText = new Text(I18N.BEESWARM_DAILY_QUEST_XP_TOTAL)
                .setScale(1.24);
        val rewardLayout = new HorizontalLayout()
                .setSpacing(32)
                .setPos(new V3(40, 0));
        val xpBar = new ProgressBar()
                .setSize(new V3(518, 20))
                .addChild(rewardLayout);
        return new HorizontalLayout()
                .setInset(14)
                .setSpacing(10)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(xpText, xpBar);
    }

    private AbstractElement<?> getQuestScrollElement() {
        val questScroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(582, 456));
        questScroll.getLayout()
                .setSpacing(14);
        questScroll.getBar()
                .setColor(Palette.GRAY_DARK_28);
        questScroll.getHandle()
                .setColor(Palette.GRAY_DARK_62);

        return new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(622, 484));
    }

    private AbstractElement<?> getRewardElement(DailyRewardData rewardData,
                                                DailyProgressData progressData) {
        val rewardImage = new Image()
                .setSize(new V3(32, 32))
                .setPos(new V3(0, 10))
                .setOriginAndAlign(Relative.TOP);
        ImageUtil.setTexture(rewardImage, rewardData.getTexture());
        val requiredXpText = new Text(String.valueOf(rewardData.getXp()))
                .setPos(new V3(0, -10))
                .setOriginAndAlign(Relative.BOTTOM);

        val claimed = progressData.getClaimedRewards().contains(rewardData.getXp());
        val button = new Button()
                .setButtonColor(claimed ? ButtonColor.BLUE_62 : ButtonColor.GRAY_62)
                .setActiveInstant(!claimed)
                .setSize(new V3(60, 80))
                .addChild(rewardImage, requiredXpText);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {

        });

        return button;
    }

    private AbstractElement<?> getQuestElement(DailyQuestData questData,
                                               DailyProgressData progressData) {
        val requirement = questData.getRequirement();
        val value = questData.getRequiredValue();
        val progress = progressData.getProgressMap().getOrDefault(questData.getId(), 0);
        val xpReward = questData.getXpReward();

        val requirementText = new Text(I18n.of(I18N.BEESWARM_DAILY_QUEST_REQUIREMENT, I18n.of(requirement, value)))
                .setPos(new V3(14, 14));
        val progerssText = new Text(I18n.of(I18N.BEESWARM_DAILY_QUEST_PROGRESS, progress, value))
                .setPos(new V3(-14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        val rewardText = new Text(I18n.of(I18N.BEESWARM_DAILY_QUEST_REWARD, xpReward))
                .setPos(new V3(-14, 14));

        return new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(582, 74))
                .addChild(requirementText, progerssText, rewardText);
    }

}
