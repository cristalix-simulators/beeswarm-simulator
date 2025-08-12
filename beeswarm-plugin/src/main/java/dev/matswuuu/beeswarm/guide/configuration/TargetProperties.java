package dev.matswuuu.beeswarm.guide.configuration;

import gg.cristalix.wada.component.target.data.Target;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class TargetProperties {

    boolean leftSide;
    boolean tab;
    List<TargetInfoProperties> targets;

    Target target;

    public Target getTarget() {
        if (target != null) return target;
        var targets = this.targets.stream()
                .map(TargetInfoProperties::getTargetInfo)
                .toList();
        target = Target.builder()
                .leftSide(leftSide)
                .tab(tab)
                .targets(targets)
                .build();
        return target;
    }

}
