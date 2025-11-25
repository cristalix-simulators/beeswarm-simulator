package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletConfiguration;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.amulet.handler.AmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.DefaultAmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.stat.AmuletStatHandler;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.payload.amulet.AmuletEquipPayload;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@EnableConfigurationProperties(AmuletConfiguration.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService {

    StatService statService;
    MessageService messageService;
    AmuletConfiguration amuletConfiguration;
    List<AmuletHandler> handlers;
    List<AmuletStatHandler> statHandlers;

    public Map<String, AmuletDefinition> getAmuletDefinitionMap() {
        return amuletConfiguration.getAmuletMap();
    }

    public AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletConfiguration.getAmuletMap().get(amuletName);
    }

    public Amulet generate(User gamePlayer, Map<String, Double> amulets) {
        var definitionMap = new HashMap<AmuletDefinition, Double>();
        for (var e : amulets.entrySet()) {
            var definition = getAmuletDefinition(e.getKey());
            var probability = e.getValue();
            definitionMap.put(definition, probability);
        }

        var amuletDefinition = handlers.stream()
                .filter(handler -> handler.match(definitionMap))
                .map(handler -> handler.getRandom(gamePlayer, definitionMap))
                .findFirst()
                .orElse(new DefaultAmuletHandler().getRandom(gamePlayer, definitionMap));

        var totalBuffs = new HashMap<String, Stat>();
        for (var generator : statHandlers) {
            for (var e : generator.generate(gamePlayer, amuletDefinition).entrySet()) {
                var key = e.getKey();
                var value = e.getValue();
                var stat = totalBuffs.get(key);
                if (stat == null) {
                    stat = statService.getStat(e.getKey(), e.getValue()).copy();
                } else {
                    stat.setValue(stat.getValue() + value);
                }

                totalBuffs.put(key, stat);
            }
        }

        return Amulet.builder()
                .type(amuletDefinition.getType())
                .name(amuletDefinition.getName())
                .originalStats(totalBuffs)
                .receivedTime(System.currentTimeMillis())
                .build();
    }

    public void equipAmulet(User gamePlayer, Amulet amulet, boolean history) {
        var amuletMap = gamePlayer.getAmulets();
        var oldAmulet = amuletMap.put(amulet.getType(), amulet);

        if (oldAmulet != null) {
            if (history) {
                amuletMap.addLastAmulet(oldAmulet);
            }

            statService.unequipStative(gamePlayer, oldAmulet);
        }

        statService.equipStative(gamePlayer, amulet);
        sendAmulet(gamePlayer, Set.of(amulet));
    }

    public void removeAmulet(User gamePlayer, String type) {
        var amulet = gamePlayer.getAmulets().getCurrent().remove(type);
        if (amulet != null) {
            statService.unequipStative(gamePlayer, amulet);
        }
    }

    public void sendAmulet(User gamePlayer, Collection<Amulet> amulets) {
        var payload = new AmuletEquipPayload(amulets);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_EQUIP,
                payload, JsonMessageSerializer.class);
    }

    public void giveAmulet(User gamePlayer, Amulet amulet) {
        new AmuletGeneratedEvent(gamePlayer, amulet).callEvent();

        var amuletMap = gamePlayer.getAmulets();
        var type = amulet.getType();
        if (amuletMap.containsKey(type)) {
            amuletMap.getStash().put(type, amulet);
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                    I18N.BEESWARM_CHAT_AMULET_STASH_NEW_AMULET, amulet.getLocalizedName());
        } else {
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                    I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
            equipAmulet(gamePlayer, amulet, true);
        }
    }

    public Amulet giveAmulet(User gamePlayer, Map<String, Double> amulets) {
        var amulet = generate(gamePlayer, amulets);
        giveAmulet(gamePlayer, amulet);
        return amulet;
    }

    public void changeAmulet(User gamePlayer, String amuletType) {
        var stash = gamePlayer.getAmulets().getStash();
        var amulet = stash.remove(amuletType);
        if (amulet != null) {
            equipAmulet(gamePlayer, amulet, true);
        }
    }

    private Map<String, AmuletDefinition.Buff> getStatsRangeMap(AmuletDefinition definition) {
        var buffs = definition.getBuffs();

        var minStats = new HashMap<String, AmuletDefinition.Buff>();
        for (var buff : buffs) {
            minStats.put(buff.getName(), buff);
        }
        return minStats;
    }

    public void normalizeAmulets(User gamePlayer) {
        var amulets = gamePlayer.getAmulets().values();
        for (var amulet : amulets) {
            var definition = getAmuletDefinition(amulet.getName());
            var rangeMap = getStatsRangeMap(definition);
            amulet.getOriginalStats().replaceAll((k, v) -> {
                var buff = rangeMap.get(k);
                if (buff == null) return v; // In case with moon amulet (CAPACITY)
                var value = Math.max(buff.getMin(), Math.min(buff.getMax(), v.getValue()));
                return v.setValue(value);
            });
        }
    }

}
