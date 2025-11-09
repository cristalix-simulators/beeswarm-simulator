package dev.matswuuu.beeswarm.field.flower.state;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.IceStateData;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlowerIceStateService implements FlowerStateHandler<IceStateData> {

    boolean enabled = true;

    public void freeze(FlowerBlock flowerBlock, long millis) {
        if (!enabled) return;

        var removeTime = System.currentTimeMillis() + millis;
        var state = flowerBlock.<IceStateData>getState(FlowerStateKey.ICE);
        if (state == null) {
            state = new IceStateData(removeTime);
        } else {
            state.setRemoveTime(removeTime);

            var nextLevel = state.getLevel() + 1;
            if (nextLevel < IceStateData.MAX_LEVEL) {
                state.setLevel(nextLevel);
            }
        }

        flowerBlock.setState(state);
    }

    @Override
    public Class<? extends FlowerStateData> getTargetClass() {
        return IceStateData.class;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeState(FlowerBlock flowerBlock, IceStateData stateData) {
        var block = flowerBlock.getUnderBlock();
        flowerBlock.removeUnderBlockState(block.getType(), block.getData());
    }

}
