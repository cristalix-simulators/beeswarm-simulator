package dev.matswuuu.beeswarm.effect.container;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@ToString(callSuper = true)
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldEffectContainer extends StackableEffectContainer {

    Map<String, Float> fieldBuffs;
    String field;

    @PersistenceCreator
    public FieldEffectContainer(String effectId,
                                String texture, // do not remove "texture" for correct deserialization
                                String localizedName,
                                Map<String, Float> buffs,
                                double duration,
                                boolean isRestoringDuration,
                                long start,
                                long end,
                                int maxAmount,
                                Map<String, Float> fieldBuffs,
                                String field) {
        super(effectId, field + "_field", localizedName, buffs, duration, isRestoringDuration, start, end, maxAmount);
        this.fieldBuffs = fieldBuffs;
        this.field = field;
    }

    public static abstract class FieldEffectContainerBuilder<C extends FieldEffectContainer, B extends FieldEffectContainerBuilder<C, B>>
            extends StackableEffectContainer.StackableEffectContainerBuilder<C, B> {

        public B field(String field) {
            this.field = field;
            super.texture(field + "_field");
            return self();
        }

    }

}
