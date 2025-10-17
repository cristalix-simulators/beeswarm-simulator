package dev.matswuuu.beeswarm.controller.bee;

import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.TimeRandomUtils;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.time.Duration;
import java.util.*;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class BeeEntityController {

    private static final double SPEED_MULTIPLIER = 0.5;
    public static final Collection<Integer> POLLEN_ID = Arrays.asList(38, 3154);

    List<BeeHandler> handlers = new ArrayList<>();
    List<V3> positions;

    public BeeEntityController() {
        val radius = (int) Math.sqrt(50 / 2D);
        positions = getArea(radius);
    }

    public static List<V3> getArea(int radius) {
        val area = new ArrayList<V3>();
        for (int x = -radius; x < radius; x++) {
            for (int z = -radius; z < radius; z++) {
                area.add(new V3(x, 0, z));
            }
        }
        area.sort(Comparator.comparing(V3::hashCode));
        return area;
    }

    abstract public V3 getPlayerPosition(UUID playerId);

    abstract public int getBlockId(UUID playerId, int x, int y, int z);

    public final int getBlockId(UUID playerId, double x, double y, double z) {
        return getBlockId(playerId, (int) x, (int) y, (int) z);
    }

    public void registerHandler(BeeHandler handler) {
        handlers.add(handler);
        handlers.sort(Comparator.comparingInt(BeeHandler::getPriority));
    }

    @SuppressWarnings("unchecked")
    public <T extends BeeHandler> T getHandler(Class<T> type) {
        for (val handler : handlers) {
            if (type.isAssignableFrom(handler.getClass())) return (T) handler;
        }

        return null;
    }

    public boolean isTargetReached(EntityBee bee) {
        val position = bee.getPosition();
        val target = bee.getTarget();
        if (position == null || target == null) return false;
        return position.squaredDistance(target) <= 0.01;
    }

    private V3 interpolate(V3 current, V3 last, float partialTicks) {
        return current.copy().subtract(last).multiply(partialTicks).add(last);
    }

    public V3 getPosition(EntityBee bee, V3 target) {
        val currentPosition = bee.getPosition();
        val speed = bee.getSpeed() + SPEED_MULTIPLIER;
        val direction = target.copy()
                .subtract(currentPosition)
                .normalize()
                .multiply(speed);
        return currentPosition.copy().add(direction);
    }

    public void move(UUID playerId, int beeIndex, EntityBee bee, float partialTicks) {
        V3 target = null;
        for (val handler : handlers) {
            target = handler.handle(playerId, beeIndex, bee);
            if (target != null) {
                bee.setTarget(target);
                break;
            }
        }

        if (target == null) {
            val beePosition = TimeRandomUtils.getElement(positions, beeIndex).copy();
            beePosition.add(getPlayerPosition(playerId));
            target = beePosition;
            bee.setPitch(0);
        }

        bee.setPrevPosition(bee.getPosition().copy());
        val beePosition = getPosition(bee, target);
        val pos = interpolate(beePosition, bee.getPrevPosition(), partialTicks);
        bee.setPosition(pos);
    }

}
