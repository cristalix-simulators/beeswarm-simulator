package dev.matswuuu.beeswarm.controller.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.BeeHandler;
import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.TimeRandomUtils;
import dev.matswuuu.beeswarm.util.V3;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class BeeGatherHandler implements BeeHandler {

    Map<UUID, Map<Integer, GatheringBeeData>> gathernigBeeMap = new HashMap<>();
    List<V3> gatheringArea = BeeEntityController.getArea(7);
    BeeEntityController beeEntityController;

    protected BeeGatherHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    private V3 getTargetBlock(UUID playerId, int beeIndex) {
        val playerPosition = beeEntityController.getPlayerPosition(playerId);
        val playerY = playerPosition.getY();

        V3 block = null;
        var blockId = 0;
        var py = playerPosition.getY();
        while (py > 0 && playerY - py < 5) {
            val b = TimeRandomUtils.getElement(gatheringArea, beeIndex).copy();
            b.add(playerPosition).setY(py);

            blockId = beeEntityController.getBlockId(playerId, b.getX(), b.getY(), b.getZ());
            if (BeeEntityController.POLLEN_ID.contains(blockId)) {
                block = b;
                break;
            }

            py--;
        }

        return block;
    }

    private GatheringBeeData getData(UUID playerId, int beeIndex) {
        val map = gathernigBeeMap.computeIfAbsent(playerId, k -> new HashMap<>());

        var data = map.get(beeIndex);
        if (data == null) {
            val target = getTargetBlock(playerId, beeIndex);
            if (target == null) return null;

            data = new GatheringBeeData(target);
            map.put(beeIndex, data);
        }

        if (data.getStartTime() < System.currentTimeMillis() - 3_000) {
            removeData(playerId, beeIndex);
            return null;
        }

        return data;
    }

    public abstract void gather(UUID playerId, int beeIndex, V3 block);

    public void removeData(UUID playerId, int beeIndex) {
        val map = gathernigBeeMap.get(playerId);
        if (map != null) {
            map.remove(beeIndex);
            if (map.isEmpty()) gathernigBeeMap.remove(playerId);
        }
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        val data = getData(playerId, beeIndex);
        if (data == null) return null;

        val target = data.getTarget();
        if (!beeEntityController.isTargetReached(bee)) return target;

        val leans = data.getLeans() + 1;
        val pitch = data.getPitch() + (leans % 2 == 0 ? -2 : 2);
        data.setPitch(pitch);
        bee.setPitch(pitch);
        if (pitch == 0 || pitch == 70) data.setLeans(leans);

        if (leans >= 2) {
            gather(playerId, beeIndex, target);
            removeData(playerId, beeIndex);
            return null;
        }

        return target;
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    private static class GatheringBeeData {

        final long startTime = System.currentTimeMillis();
        final V3 target;

        float pitch;
        int leans;

    }

}
