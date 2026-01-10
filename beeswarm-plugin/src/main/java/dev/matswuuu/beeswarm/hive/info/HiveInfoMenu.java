package dev.matswuuu.beeswarm.hive.info;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.chat.event.PlayerChatPayload;
import dev.matswuuu.beeswarm.chat.listener.PlayerChatMessageListener;
import dev.matswuuu.beeswarm.data.entity.bee.BeeColor;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.hive.info.payload.HiveInfoOpenPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NumberFormatter;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.tab.ITabService;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoMenu {

    Map<String, dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData> beeTypeMap = new HashMap<>();
    BeeService beeService;
    DescriptionService descriptionService;
    MessageService messageService;
    ITabService tabService;
    ISocketClient socketClient;
    private final PlayerChatMessageListener playerChatMessageListener;

    @PostConstruct
    public void init() {
        for (var beeType : beeService.getBeeTypes()) {
            var abilities = new ArrayList<dev.matswuuu.beeswarm.data.entity.bee.BeeAbilityData>();
            for (var e : beeType.getAbilities().entrySet()) {
                var abilityName = e.getKey();
                var abilityProperties = e.getValue();
                var description = descriptionService.getJsonDescription(abilityName);
                var data = new dev.matswuuu.beeswarm.data.entity.bee.BeeAbilityData(abilityName, description, abilityProperties.gifted());
                abilities.add(data);
            }

            var data = dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData.builder()
                    .name(beeType.getName())
                    .color(BeeColor.valueOf(beeType.getColor().name()))
                    .rarity(Rarity.valueOf(beeType.getRarity().name()))
                    .damage(beeType.getDamage())
                    .gatherAmount(beeType.getGatherAmount())
                    .productionAmount(beeType.getProductionAmount())
                    .passives(beeType.getPassives())
                    .giftedBonus(beeType.getGiftedBonus().values())
                    .abilities(abilities)
                    .build();
            beeTypeMap.put(beeType.getName(), data);
        }
    }

    public void open(User gamePlayer) {
        var bees = gamePlayer.getBees();
        var beeDataList = new ArrayList<dev.matswuuu.beeswarm.data.entity.bee.BeeData>();
        for (var bee : bees) {
            dev.matswuuu.beeswarm.data.entity.bee.BeeData data;
            if (bee == null) {
                data = null;
            } else {
                data = dev.matswuuu.beeswarm.data.entity.bee.BeeData.builder()
                        .name(bee.getBeeType().getName())
                        .level(bee.getLevel())
                        .bond(bee.getBond())
                        .gifted(bee.isGifted())
                        .build();
            }
            beeDataList.add(data);
        }

        Set<String> discoveredBees;
        if (gamePlayer.isVip()) {
            discoveredBees = gamePlayer.getBees().getDiscoveredBeesMap().keySet();
        } else {
            discoveredBees = null;
        }

        var payload = new HiveInfoOpenPayload(beeTypeMap, beeDataList, discoveredBees);
        messageService.send(gamePlayer, MessageChannel.HIVE_INFO_SCREEN_OPEN, payload);
    }

    private TranslatableComponent getKey(String i18n, Object value, boolean last) {
        return new TranslatableComponent(I18n.of(
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_SHARE_KEY, i18n, value, last ? " " : "\n"));
    }

    private String getTotal(List<dev.matswuuu.beeswarm.data.entity.bee.BeeData> bees,
                            Function<dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData, Integer> extraction,
                            double percent,
                            double giftedPercent) {
        val total = BeeUtil.getTotal(bees, beeTypeMap, extraction, percent, giftedPercent);
        return NumberFormatter.formatNumber(total);
    }

    @Cooldown(value = 1, id = "hive-share", timeUnit = TimeUnit.MINUTES)
    public void shareHive(User gamePlayer) {
        var beeList = new ArrayList<dev.matswuuu.beeswarm.data.entity.bee.BeeData>();
        for (var bee : gamePlayer.getBees()) {
            dev.matswuuu.beeswarm.data.entity.bee.BeeData data;
            if (bee == null) {
                data = null;
            } else {
                data = dev.matswuuu.beeswarm.data.entity.bee.BeeData.builder()
                        .name(bee.getBeeType().getName())
                        .level(bee.getLevel())
                        .bond(bee.getBond())
                        .gifted(bee.isGifted())
                        .build();
            }
            beeList.add(data);
        }

        var discoveredBees = gamePlayer.getBees().getDiscoveredBees();
        var textBuilder = new ComponentBuilder("")
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_BEES,
                        beeList.stream().filter(Objects::nonNull).count(), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GIFTED_BEES,
                        BeeUtil.getTotalGifted(beeList), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DOMINATING_COLOR,
                        BeeUtil.getDominatingColor(beeList, beeTypeMap), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GATHER,
                        getTotal(beeList, dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData::getGatherAmount, BeeUtil.GATHER, BeeUtil.GATHER_GIFTED), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_PRODUCTION,
                        getTotal(beeList, dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData::getProductionAmount, BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_DAMAGE,
                        getTotal(beeList, dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData::getDamage, BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DISCOVERED_BEES,
                        gamePlayer.isVip() ? discoveredBees : "\uE36A", false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MIN_LEVEL,
                        BeeUtil.getMinLevel(beeList), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MAX_LEVEL,
                        BeeUtil.getMaxLevel(beeList), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_AVERAGE_LEVEL,
                        new DecimalFormat("###.##").format(BeeUtil.getAverageLevel(beeList)), true));
        var hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_TEXT, textBuilder.create());

        tabService.getDefaultTabView().getFormattedComponent(gamePlayer.getId()).thenAccept(baseComponent -> {
            var component = new TranslatableComponent(
                    I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_SHARE_HIVE, baseComponent.toLegacyText()));
            var message = new ComponentBuilder(component)
                    .event(hoverEvent)
                    .create();
            var chatEvent = PlayerChatPayload.builder()
                    .json(ComponentSerializer.toString(message))
                    .build();
            playerChatMessageListener.onMessageReceived(chatEvent);
            socketClient.write(BoosterService.NAMESPACE, chatEvent);
        });

    }

}
