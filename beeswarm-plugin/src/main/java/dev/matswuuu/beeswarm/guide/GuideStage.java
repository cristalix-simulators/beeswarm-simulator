package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.guide.configuration.TargetProperties;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.patharrow.data.PathArrow;
import gg.cristalix.wada.component.target.data.Target;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class GuideStage {

    @NotNull
    String location;
    @NotEmpty
    List<String> dialogues;
    @Nullable
    TargetProperties target;

    @NonFinal
    Target wadaTarget;
    @NonFinal
    FlexibleNPC npc;
    @NonFinal
    PathArrow pathArrow;

}
