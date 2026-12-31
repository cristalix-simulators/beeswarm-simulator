package dev.matswuuu.simulator.beeswarm.bee.glossary;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.random.IntRange;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class BeeGlossaryItemsPayloadListener
        implements PayloadListener<GlossaryMenuPayload> {

    private final MessageService messageService;
    private final ConfigSupplier<BeeConfig> beeConfig;
    private final BeeAbilityService beeAbilityService;

    public BeeGlossaryItemsPayloadListener(
            MessageService messageService,
            ConfigSupplier<BeeConfig> beeConfig,
            BeeAbilityService beeAbilityService
    ) {
        this.messageService = messageService;
        this.beeConfig = beeConfig;
        this.beeAbilityService = beeAbilityService;
    }

    @Override
    public @NotNull String getChannel() {
        return BeeGlossaryMenuPayload.REQUEST_BEE_GLOSSARY;
    }

    @Override
    public void onMessage(@NotNull Player player, @NotNull GlossaryMenuPayload request) {
        BeeGlossaryMenuPayload response = new BeeGlossaryMenuPayload();
        response.setCategory(BeeGlossaryMenuPayload.CATEGORY);
        response.setOffset(request.getOffset());
        response.setBeeObjects(new ArrayList<>());

        List<BeeDefinition> definitions = beeConfig.get().getBees()
                .stream()
                .sorted(Comparator.comparing((BeeDefinition definition) -> definition.getRarity().ordinal())
                        .thenComparing(BeeDefinition::getName))
                .toList();
        response.setTotal(definitions.size());

        if (!BeeGlossaryMenuPayload.CATEGORY.equals(request.getCategory()) || request.getOffset() < 0) {
            messageService.send(
                    player,
                    BeeGlossaryMenuPayload.RESPONSE_BEE_GLOSSARY,
                    response
            );
            return;
        }

        List<BeeGlossaryMenuPayload.BeeObjectData> items = new ArrayList<>(definitions.size());
        for (int i = request.getOffset(); i < definitions.size(); i++) {
            items.add(toBee(definitions.get(i)));
        }
        response.setBeeObjects(items);

        messageService.send(
                player,
                BeeGlossaryMenuPayload.RESPONSE_BEE_GLOSSARY,
                response
        );
    }

    private BeeGlossaryMenuPayload.BeeObjectData toBee(BeeDefinition definition) {
        BeeGlossaryMenuPayload.BeeObjectData data = new BeeGlossaryMenuPayload.BeeObjectData();

        data.setName(definition.getName());
        data.setDisplayName(definition.getDisplayName());
        data.setDisplay(definition.getModelDisplay());
        data.setRarity(definition.getRarity());
        data.setAvailable(true);

        StatRangeSet emptyStats = new StatRangeSet();
        emptyStats.setCount(new IntRange(0, 0));
        emptyStats.setStats(Collections.emptySet());
        data.setStats(emptyStats);

        data.setColor(definition.getColor());
        data.setGatherAmount(definition.getGatherAmount());
        data.setConversionAmount(definition.getConversionAmount());
        data.setDamage(definition.getDamage());
        data.setAbilities(definition.getAbilities().stream()
                .flatMap(properties -> toAbility(properties).stream())
                .sorted(Comparator.comparing(BeeGlossaryMenuPayload.AbilityData::getDisplayName))
                .toList());

        return data;
    }

    private Optional<BeeGlossaryMenuPayload.AbilityData> toAbility(BeeAbilityProperties properties) {
        return beeAbilityService.getDefinition(properties.getName())
                .map(definition -> {
                    BeeGlossaryMenuPayload.AbilityData data = new BeeGlossaryMenuPayload.AbilityData();
                    data.setDisplayName(definition.getDisplayName());
                    data.setModelDisplay(definition.getModelDisplay());
                    data.setProbability(properties.getProbability());
                    data.setSpawnCooldownMillis(properties.getSpawnCooldown().toMillis());
                    return data;
                });
    }

}
