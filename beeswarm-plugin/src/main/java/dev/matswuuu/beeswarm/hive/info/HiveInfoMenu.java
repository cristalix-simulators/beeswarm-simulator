package dev.matswuuu.beeswarm.hive.info;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.chat.event.PlayerChatEvent;
import dev.matswuuu.beeswarm.data.Stat;
import dev.matswuuu.beeswarm.data.bee.*;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.hive.info.payload.HiveInfoOpenPayload;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.data.CountableStat;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.Topics;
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
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;
import ru.cristalix.core.tab.ITabService;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoMenu {

    Map<String, BeeTypeData> beeTypeMap = new HashMap<>();
    BeeService beeService;
    StatService statService;
    DescriptionService descriptionService;
    MessageService messageService;
    ITabService tabService;
    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;

    @PostConstruct
    public void init() {
        for (var beeType : beeService.getBeeTypes()) {
            var abilities = new ArrayList<BeeAbilityData>();
            for (var ability : beeType.getAbilities().keySet()) {
                var description = descriptionService.getJsonDescription(ability);
                var data = new BeeAbilityData(ability, description, false);
                abilities.add(data);
            }

            var data = BeeTypeData.builder()
                    .name(beeType.getName())
                    .color(BeeColor.valueOf(beeType.getColor().name()))
                    .rarity(BeeRarity.valueOf(beeType.getRarity().name()))
                    .damage(beeType.getDamage())
                    .gatherAmount(beeType.getGatherAmount())
                    .productionAmount(beeType.getProductionAmount())
                    .passives(beeType.getPassives())
                    .giftedBonus(getStats(beeType.getGiftedBonus()))
                    .abilities(abilities)
                    .build();
            beeTypeMap.put(beeType.getName(), data);
        }
    }

    private Stat getStat(String name, float value) {
        var s = statService.getStat(name, value);
        return Stat.builder()
                .name(s.getName())
                .value(s.getValue())
                .defaultValue(s.getDefaultValue())
                .countable(s instanceof CountableStat)
                .build();
    }

    private Set<Stat> getStats(Map<String, Float> statMap) {
        var stats = new HashSet<Stat>();
        for (var e : statMap.entrySet()) {
            stats.add(getStat(e.getKey(), e.getValue()));
        }
        return stats;
    }

    public void open(User gamePlayer) {
        var bees = gamePlayer.getBees();
        var beeDataList = new ArrayList<BeeData>();
        for (var bee : bees) {
            BeeData data;
            if (bee == null) {
                data = null;
            } else {
                data = BeeData.builder()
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

    private String getTotal(List<BeeData> bees,
                            Function<BeeTypeData, Integer> extraction,
                            double percent,
                            double giftedPercent) {
        val total = BeeUtil.getTotal(bees, beeTypeMap, extraction, percent, giftedPercent);
        return NumberFormatter.formatNumber(total);
    }

    @Cooldown(value = 1, id = "hive-share", timeUnit = TimeUnit.MINUTES)
    public void shareHive(User gamePlayer) {
        var beeList = new ArrayList<BeeData>();
        for (var bee : gamePlayer.getBees()) {
            BeeData data;
            if (bee == null) {
                data = null;
            } else {
                data = BeeData.builder()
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
                        getTotal(beeList, BeeTypeData::getGatherAmount, BeeUtil.GATHER, BeeUtil.GATHER_GIFTED), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_PRODUCTION,
                        getTotal(beeList, BeeTypeData::getProductionAmount, BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED), false))
                .append(getKey(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_DAMAGE,
                        getTotal(beeList, BeeTypeData::getDamage, BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED), false))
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
            var chatEvent = PlayerChatEvent.builder()
                    .json(ComponentSerializer.toString(message))
                    .build();
            kafkaTemplate.send(Topics.CHAT, chatEvent);
        });

    }

}
