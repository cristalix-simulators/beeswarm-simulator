package dev.matswuuu.beeswarm.glossary.page.mob;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryMobPageLoadPayload;
import dev.matswuuu.beeswarm.util.*;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.AbstractScrollView;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MobGlossaryPage extends AbstractGlossaryPage {

    AbstractScrollView<GridLayout, ?> mobScroll;
    ItemRender mobItemRender;
    Text mobNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    @NonFinal
    Map<String, GlossaryMobPageLoadPayload.MobData> mobDataMap;

    public MobGlossaryPage() {
        super("mob", "green_mark");

        mobScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(388, 430 + 10));
        mobScroll.getLayout()
                .setSpacing(14)
                .setRows(-1)
                .setColumns(3);
        mobScroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        mobScroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));
        leftBlock.addChild(mobScroll);


        mobItemRender = new ItemRender()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        mobNameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .addFormatter(string -> string.replaceAll("§.", ""))
                .setAutoSkip(200)
                .setScale(1.24)
                .setColor(Palette2.TEXT_GRAY)
                .setPos(new V3(76, 32))
                .setOrigin(Relative.LEFT);
        val mobMask = new CarvedRectangle()
                .setColor(Palette.WHITE_0)
                .setOutlineColor(Palette2.BROWN)
                .setSize(new V3(64, 64))
                .addChild(mobItemRender, mobNameText);

        scroll = new VerticalScrollView<>(VerticalLayout.class)
                .setDisableBarOnInactive(true)
                .setSize(new V3(402, 344));
        scroll.getLayout()
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        scroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));

        val rightLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(mobMask, scroll);

        rightBlock.addChild(rightLayout);
    }

    private void setFirst() {
        mobDataMap.values().stream()
                .findFirst()
                .map(GlossaryMobPageLoadPayload.MobData::getName)
                .ifPresent(this::select);
    }

    @Override
    public void load(JsonObject jsonObject) {
        val payload = JsonUtils.GSON.fromJson(jsonObject, GlossaryMobPageLoadPayload.class);
        this.mobDataMap = payload.getMobDataMap();

        for (val mobData : mobDataMap.values()) {
            val mobName = mobData.getName();
            val skull = SkullUtil.createSkullWithSkin(
                    String.format("https://storage.c7x.dev/matswuuu/beeswarm/v4.0.0/textures/gui/glossary/mob/%s.png", mobData.getRelativeName()));
            val itemRender = new ItemRender(skull)
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);
            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(mobName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> select(mobData));

            mobScroll.addChild(button);
        }

        setFirst();
    }

    private void select(GlossaryMobPageLoadPayload.MobData mobData) {
        val amuletName = mobData.getName();
        mobScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(amuletName, Button.class).setActive(false);

        val skull = SkullUtil.createSkullWithSkin(
                String.format("https://storage.c7x.dev/matswuuu/beeswarm/v4.0.0/textures/gui/glossary/mob/%s.png", mobData.getRelativeName()));
        mobItemRender.setItem(skull);
        mobNameText.setValue(mobData.getLocalizedName());

        val spawnPoint = mobData.getSpawnPoint();
        val respawnTime = TimeFormatter.ofMilliseconds(mobData.getRespawnDuration())
                .with(TimeFormatter.TimeField.DAY)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .get();
        val characteristics = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_LEVEL,
                mobData.getLevel(),
                I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_DAMAGE,
                mobData.getDamage(),
                I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_HEALTH,
                NumberFormatter.formatNumber(mobData.getMaxHealth()),
                I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_RESPAWN_DURATION,
                respawnTime,
                I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_SPAWN,
                I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_MOB_SPAWN_VALUE,
                        String.format(I18NPattern.WORLD_LOCALIZED_NAME_PATTERN, mobData.getSpawnWorld()),
                        (int) spawnPoint.getX(), (int) spawnPoint.getY(), (int) spawnPoint.getZ())
        );

        val characteristicsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_CHARACTERISTICS);
        characteristicsLayout.setCharacteristics(characteristics, characteristics.size() > 1);

        val rewardLayout = new RewardLayout("Награды");
        rewardLayout.setRewards(mobData.getReward());

        scroll.clearChildren();
        scroll.addChild(characteristicsLayout, rewardLayout);
    }

    @Override
    public void select(String key) {
        val amuletDefinition = mobDataMap.get(key);
        select(amuletDefinition);
    }

}
