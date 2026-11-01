package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.random.IntRange;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class SproutGlossaryItemsPayloadListener
        implements PayloadListener<GlossaryMenuPayload> {

    private final MessageService messageService;
    private final ConfigSupplier<SproutConfig> sproutConfig;
    private final FieldService fieldService;
    private final GameObjectService gameObjectService;

    public SproutGlossaryItemsPayloadListener(
            MessageService messageService,
            ConfigSupplier<SproutConfig> sproutConfig,
            FieldService fieldService,
            GameObjectService gameObjectService
    ) {
        this.messageService = messageService;
        this.sproutConfig = sproutConfig;
        this.fieldService = fieldService;
        this.gameObjectService = gameObjectService;
    }

    @Override
    public @NotNull String getChannel() {
        return SproutGlossaryMenuPayload.REQUEST_SPROUT_GLOSSARY;
    }

    @Override
    public void onMessage(@NotNull Player player, @NotNull GlossaryMenuPayload request) {
        SproutGlossaryMenuPayload response = new SproutGlossaryMenuPayload();
        response.setCategory(SproutGlossaryMenuPayload.CATEGORY);
        response.setOffset(request.getOffset());
        response.setSproutObjects(new ArrayList<>());
        response.setFields(new LinkedHashMap<>());

        List<SproutDefinition> definitions = sproutConfig.get().getSprouts()
                .stream()
                .sorted(Comparator.comparing(SproutDefinition::getName))
                .toList();
        response.setTotal(definitions.size());

        if (!SproutGlossaryMenuPayload.CATEGORY.equals(request.getCategory()) || request.getOffset() < 0) {
            messageService.send(
                    player,
                    SproutGlossaryMenuPayload.RESPONSE_SPROUT_GLOSSARY,
                    response
            );
            return;
        }

        List<SproutGlossaryMenuPayload.SproutObjectData> items = new ArrayList<>(definitions.size());
        for (int i = request.getOffset(); i < definitions.size(); i++) {
            items.add(toSprout(definitions.get(i)));
        }
        response.setSproutObjects(items);

        response.setFields(fieldService.getFields().stream()
                .collect(Collectors.toMap(Field::getName, this::toField)));

        messageService.send(
                player,
                SproutGlossaryMenuPayload.RESPONSE_SPROUT_GLOSSARY,
                response
        );
    }

    private SproutGlossaryMenuPayload.SproutObjectData toSprout(SproutDefinition definition) {
        SproutGlossaryMenuPayload.SproutObjectData data = new SproutGlossaryMenuPayload.SproutObjectData();

        data.setName(definition.getName());
        data.setDisplayName(definition.getDisplayName());
        data.setDisplay(definition.getTextureDisplay());
        data.setAvailable(true);

        StatRangeSet emptyStats = new StatRangeSet();
        emptyStats.setCount(new IntRange(0, 0));
        emptyStats.setStats(Collections.emptySet());
        data.setStats(emptyStats);

        data.setSpawnProbability(definition.getSpawnProbability());
        data.setLifetimeMillis(definition.getLifetime().toMillis());
        data.setHealth(definition.getHealth());
        data.setRewards(definition.getRewards().stream()
                .map(this::toReward)
                .collect(Collectors.toSet()));
        Map<String, Set<SproutGlossaryMenuPayload.SproutRewardData>> fieldRewards = new LinkedHashMap<>();
        for (Map.Entry<String, Set<SproutReward>> entry : definition.getFieldRewards().entrySet()) {
            fieldRewards.put(entry.getKey(), entry.getValue().stream()
                    .map(this::toReward)
                    .collect(Collectors.toSet()));
        }
        data.setFieldRewards(fieldRewards);

        return data;
    }

    private SproutGlossaryMenuPayload.FieldData toField(Field field) {
        SproutGlossaryMenuPayload.FieldData data = new SproutGlossaryMenuPayload.FieldData();
        data.setDisplayName(field.getDisplayName());
        data.setDisplay(field.getTextureDisplay());
        return data;
    }

    private SproutGlossaryMenuPayload.SproutRewardData toReward(SproutReward reward) {
        SproutGlossaryMenuPayload.SproutRewardData data = new SproutGlossaryMenuPayload.SproutRewardData();
        data.setItem(gameObjectService.create(reward.getItemName()));
        data.setProbability(reward.getProbability());
        data.setQuantity(reward.getQuantity());
        return data;
    }

}
