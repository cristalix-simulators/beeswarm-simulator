package dev.matswuuu.beeswarm.mod.service.stat;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.beeswarm.mod.screen.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModInitializedEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatService implements Manager {

    Map<String, StatDefinition> defaultStatMap = new HashMap<>();
    Multimap<String, Consumer<Float>> subscribers = HashMultimap.create();
    DynamicElementService dynamicElementService;
    PlayerService playerService;

    private void invokeSubscribers(Map<String, Float> stats) {
        val playerStatMap = playerService.getGamePlayer().getStatMap();
        for (val e : stats.entrySet()) {
            val statName = e.getKey();
            val value = e.getValue();
            playerStatMap.put(statName, value);
            subscribers.get(statName).forEach(consumer -> consumer.accept(value));
        }
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.STAT_UPDATE,
                data -> invokeSubscribers(data.readMap(String.class, float.class))
        );
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModInitializedEvent.class, event ->
                ModTransferManager.get().send(MessageChannel.STAT_SUBSCRIBERS, subscribers.keySet()));
    }

    public Stat getStat(String name, float value) {
        val statDefinition = defaultStatMap.get(name);
        if (statDefinition == null) {
            throw new IllegalArgumentException("Stat '" + name + "' not found");
        }

        return Stat.builder()
                .name(name)
                .value(value)
                .defaultValue(statDefinition.getDefaultValue())
                .countable(statDefinition.isCountable())
                .build();
    }

    public void setDefaultStatMap(Collection<StatDefinition> definitions) {
        for (val definition : definitions) {
            defaultStatMap.put(definition.getName(), definition);
        }

        dynamicElementService.<StatScrollView>getLoadingElement(StatScrollView.ID).load(definitions);
    }

    public void subscribe(String statName, Consumer<Float> consumer) {
        subscribers.put(statName, consumer);
    }

}
