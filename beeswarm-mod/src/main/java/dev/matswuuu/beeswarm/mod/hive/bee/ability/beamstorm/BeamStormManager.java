package dev.matswuuu.beeswarm.mod.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.beeswarm.mod.utils.line.Line;
import dev.matswuuu.beeswarm.mod.utils.line.LineDrawer;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeamStormManager implements Manager {

    private static final int BEAMS = 15;

    NavigableMap<Long, BeamStorm> scheduledStorms = new TreeMap<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(
                BeeAbilityActivateEvent.class,
                event -> {
                    if (event.getAbility().equals("beam-storm"))
                        summonBeamStorm(event.getData());
                }
        );
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(1, scheduledTask -> {
            val current = System.currentTimeMillis();
            val iterator = scheduledStorms.entrySet().iterator();

            while (iterator.hasNext()) {
                val e = iterator.next();
                if (e.getKey() > current) {
                    iterator.remove();
                    summonBeamStorm(e.getValue());
                }
            }
        });
    }

    private void summonBeamStorm(AdvancedByteBuf data) {
        val gifted = data.readBoolean();
        val points = new ArrayList<V3>();
        while (data.isReadable())
            points.add(new V3(data.readInt() + 0.5, data.readInt(), data.readInt() + 0.5));

        val sliced = new ArrayList<List<V3>>();
        val size = points.size();
        for (int i = 0; i < size; i += BEAMS) {
            val end = Math.min(i + BEAMS, size);
            sliced.add(points.subList(i, end));
        }

        for (val p : sliced) {
            val last = scheduledStorms.isEmpty() ?
                    System.currentTimeMillis() : scheduledStorms.lastKey();
            val executionTime = last + 2_000;
            val beamStorm = new BeamStorm(gifted, p);
            scheduledStorms.put(executionTime, beamStorm);
        }
    }

    private void summonBeamStorm(BeamStorm beamStorm) {
        val gifted = beamStorm.isGifted();
        for (val point1 : beamStorm.getPoints()) {
            val point2 = point1.clone().add(0, 100, 0);
            val palette = gifted ? Palette.WHITE : RandomUtils.nextBoolean() ? Palette.YELLOW : Palette.YELLOW_LIGHT;
            LineDrawer.add(new Line(point1, point2, 5, palette, 1, TimeUnit.SECONDS));
        }
    }

    @Value
    private static class BeamStorm {

        boolean gifted;
        Collection<V3> points;

    }
    
}
