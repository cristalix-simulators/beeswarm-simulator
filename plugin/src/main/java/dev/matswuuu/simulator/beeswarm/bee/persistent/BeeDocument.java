package dev.matswuuu.simulator.beeswarm.bee.persistent;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
public class BeeDocument extends GameObjectDocument<Bee> {

    private BigNumberDocument xp;
    private Set<StatDocument<?>> stats;

    @Override
    protected Bee read() {
        return new Bee();
    }

    @Override
    protected void write(Bee object) {
        super.write(object);
        setXp(BigNumberDocument.from(object.getXp()));
        setStats(object.getRawStats().stream()
                .map(StatDocument::from)
                .collect(Collectors.toSet()));
    }

    @Override
    protected void bind(Bee object) {
        object.setName(getName());
        object.setXp(getXp() == null ? BigNumber.ZERO : BigNumberDocument.to(getXp()));
        if (getStats() != null) {
            object.setRawStats(getStats().stream()
                    .map(StatDocument::to)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
    }

}
