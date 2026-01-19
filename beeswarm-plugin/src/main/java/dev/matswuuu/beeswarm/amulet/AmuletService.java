package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletConfiguration;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.amulet.handler.AmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.DefaultAmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.stat.AmuletStatHandler;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.payload.amulet.AmuletEquipPayload;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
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
    BeeSwarmGamePlayerService playerService;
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
                    stat.setValue(stat.multipliedValue() + value);
                }

                totalBuffs.put(key, stat);
            }
        }

        var amulet = new Amulet();
        amulet.setTimeCreated(System.currentTimeMillis());
        amulet.setOriginalStats(totalBuffs)
                .setLevel(1)
                .setId(amuletDefinition.getName())
                .setPart(amuletDefinition.getKey())
                .setName(UUID.randomUUID().toString());
        return amulet;
    }

    public void equipAmulet(User gamePlayer, Amulet amulet) {
        var oldAmulet = gamePlayer.setEquipment(amulet.getPart(), amulet);
        if (oldAmulet != null) {
            statService.unequipStative(gamePlayer, oldAmulet);
        }

        statService.equipStative(gamePlayer, amulet);
        sendAmulet(gamePlayer, Set.of(amulet));
    }

    public void sendAmulet(User gamePlayer, Collection<Amulet> amulets) {
        var payload = new AmuletEquipPayload(amulets);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_EQUIP,
                payload, JsonMessageSerializer.class);
    }

    public void giveAmulet(User gamePlayer, Amulet amulet) {
        new AmuletGeneratedEvent(gamePlayer, amulet).callEvent();

        playerService.addItem(gamePlayer, amulet, 1);
        if (gamePlayer.getEquipment(amulet.getPart()) == null) {
            equipAmulet(gamePlayer, amulet);
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                    I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
        }
    }

    public Amulet giveAmulet(User gamePlayer, Map<String, Double> amulets) {
        var amulet = generate(gamePlayer, amulets);
        giveAmulet(gamePlayer, amulet);
        return amulet;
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
        var amulets = gamePlayer.<Amulet>getItems(item -> item instanceof Amulet).values();
        for (var amulet : amulets) {
            var definition = getAmuletDefinition(amulet.getId());
            var rangeMap = getStatsRangeMap(definition);
            amulet.getOriginalStats().replaceAll((k, v) -> {
                var buff = rangeMap.get(k);
                if (buff == null) return v; // In case with moon amulet (CAPACITY)
                var value = Math.max(buff.getMin(), Math.min(buff.getMax(), v.multipliedValue()));
                return v.setValue(value);
            });
        }
    }

}
