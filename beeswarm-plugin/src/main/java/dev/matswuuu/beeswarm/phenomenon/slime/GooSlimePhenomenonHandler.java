package dev.matswuuu.beeswarm.phenomenon.slime;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.beeswarm.entity.slime.GooSlime;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.state.GooService;
import dev.matswuuu.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.configuration.GooSlimePhenomenon;
import dev.matswuuu.beeswarm.utils.PatchUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.world.ChunkLoadEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@EnableConfigurationProperties(GooSlimePhenomenon.class)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GooSlimePhenomenonHandler extends BasePhenomenonHandler<GooSlimePhenomenon> {

    Set<GooSlime> aliveSlimes = new HashSet<>();
    Multimap<Long, GooSlime> unloadedSlimes = HashMultimap.create();
    FieldService fieldService;
    GooService gooService;

    protected GooSlimePhenomenonHandler(GooSlimePhenomenon phenomenon,
                                        FieldService fieldService,
                                        GooService gooService) {
        super(phenomenon);
        this.fieldService = fieldService;
        this.gooService = gooService;
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        if (aliveSlimes.isEmpty()) return;

        var millis = phenomenon.getGooDuration().toMillis();
        var allLocations = new HashSet<Location>();

        for (var gooSlime : aliveSlimes) {
            if (unloadedSlimes.containsValue(gooSlime)) continue;

            var size = gooSlime.getSize();
            var block = gooSlime.getLocation().getBlock();
            var locations = PatchUtil.getSurroundingPatches(size * size, block);
            allLocations.addAll(locations);
        }

        gooService.setGoo(millis, allLocations);
    }

    public void spawnSlime(Field field) {
        var midLocation = field.getBoundingBox().getMid();
        var sizeRange = phenomenon.getSizeRange();
        var amount = phenomenon.getPerFieldAmountRange().getRandom();

        for (var i = 0; i < amount; i++) {
            var spawnLocation = field.getRandomFlowerBlock().getLocation();
            var gooSlime = GooSlime.builder()
                    .name("goo-slime")
                    .entityTypeId(EntityType.SLIME.typeId)
                    .speed(0.3)
                    .midLocation(midLocation)
                    .size(sizeRange.getRandom())
                    .build();
            gooSlime.createEntity(spawnLocation, null);
            aliveSlimes.add(gooSlime);
        }
    }

    public void loadSlimes(Chunk chunk) {
        if (!isActive()) return;

        var slimes = unloadedSlimes.removeAll(chunk.getChunkKey());
        if (slimes.isEmpty()) return;

        for (var slime : slimes) {
            slime.createEntity(slime.getLocation(), null);
        }
    }

    public void unloadSlimes(Chunk chunk) {
        if (!isActive()) return;

        for (var slime : aliveSlimes) {
            var location = slime.getLocation();
            if (location.getChunk().equals(chunk)) {
                unloadedSlimes.put(chunk.getChunkKey(), slime);
            }
        }
    }

    @Override
    public String getId() {
        return "goo-slime";
    }

    @Override
    public void start() {
        super.start();

        var allFields = new ArrayList<>(fieldService.getFields());
        Collections.shuffle(allFields);
        var fieldsAmount = (int) (allFields.size() * phenomenon.getFieldPercentage());
        var selectedFields = allFields.subList(0, fieldsAmount);

        for (var field : selectedFields) {
            spawnSlime(field);
        }
    }

    @Override
    public void stop() {
        super.stop();
        for (var gooSlime : aliveSlimes) {
            gooSlime.getEntity().die();
        }
        aliveSlimes.clear();
        unloadedSlimes.clear();
    }

}
