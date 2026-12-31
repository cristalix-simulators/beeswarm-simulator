package dev.matswuuu.simulator.beeswarm.mob.glossary;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardData;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.random.IntRange;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MobGlossaryItemsPayloadListener
        implements PayloadListener<GlossaryMenuPayload> {

    private final MessageService messageService;
    private final ConfigSupplier<MobConfig> mobConfig;
    private final GameObjectService gameObjectService;
    private final SimulatorWorldService worldService;

    public MobGlossaryItemsPayloadListener(
            MessageService messageService,
            ConfigSupplier<MobConfig> mobConfig,
            GameObjectService gameObjectService,
            SimulatorWorldService worldService
    ) {
        this.messageService = messageService;
        this.mobConfig = mobConfig;
        this.gameObjectService = gameObjectService;
        this.worldService = worldService;
    }

    @Override
    public @NotNull String getChannel() {
        return MobGlossaryMenuPayload.REQUEST_MOB_GLOSSARY;
    }

    @Override
    public void onMessage(@NotNull Player player, @NotNull GlossaryMenuPayload request) {
        MobGlossaryMenuPayload response = new MobGlossaryMenuPayload();
        response.setCategory(MobGlossaryMenuPayload.CATEGORY);
        response.setOffset(request.getOffset());
        response.setMobObjects(new ArrayList<>());

        List<MobDefinition> definitions = mobConfig.get().getMobs()
                .stream()
                .sorted(Comparator.comparingInt(MobDefinition::getLevel)
                        .thenComparing(MobDefinition::getId))
                .toList();
        response.setTotal(definitions.size());

        if (!MobGlossaryMenuPayload.CATEGORY.equals(request.getCategory()) || request.getOffset() < 0) {
            messageService.send(
                    player,
                    MobGlossaryMenuPayload.RESPONSE_MOB_GLOSSARY,
                    response
            );
            return;
        }

        List<MobGlossaryMenuPayload.MobObjectData> items = new ArrayList<>(definitions.size());
        for (int i = request.getOffset(); i < definitions.size(); i++) {
            items.add(toMob(definitions.get(i)));
        }
        response.setMobObjects(items);

        messageService.send(
                player,
                MobGlossaryMenuPayload.RESPONSE_MOB_GLOSSARY,
                response
        );
    }

    private MobGlossaryMenuPayload.MobObjectData toMob(MobDefinition definition) {
        MobGlossaryMenuPayload.MobObjectData data = new MobGlossaryMenuPayload.MobObjectData();

        data.setName(definition.getId());
        data.setDisplayName(definition.getDisplayName());
        data.setDisplay(definition.getModelDisplay());
        data.setLocation(worldService.getWorld(worldService.requireLocation(definition.getSpawnPoint()).getWorld())
                .map(SimulatorWorld::getDisplayName)
                .orElse(""));
        data.setAvailable(true);

        StatRangeSet emptyStats = new StatRangeSet();
        emptyStats.setCount(new IntRange(0, 0));
        emptyStats.setStats(Collections.emptySet());
        data.setStats(emptyStats);

        data.setLevel(definition.getLevel());
        data.setMaxHealth(new BigNumber(definition.getMaxHealth()));
        data.setDamage(new BigNumber(definition.getDamage()));
        data.setRespawnIntervalMillis(definition.getRespawnInterval().toMillis());
        data.setRewards(definition.getRewards().stream()
                .filter(GameObjectReward.class::isInstance)
                .map(reward -> toReward((GameObjectReward) reward))
                .toList());

        return data;
    }

    private GlossaryRewardData toReward(GameObjectReward reward) {
        GlossaryRewardData data = new GlossaryRewardData();
        data.setItem(gameObjectService.create(reward.getName()));
        data.setProbability(reward.getProbability());
        data.setQuantity(reward.getQuantity());
        return data;
    }

}
