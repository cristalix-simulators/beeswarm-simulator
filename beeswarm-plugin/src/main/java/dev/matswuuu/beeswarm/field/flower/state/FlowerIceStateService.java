package dev.matswuuu.beeswarm.field.flower.state;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.IceStateData;
import dev.matswuuu.beeswarm.field.flower.data.WaterStateData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerIceStateService implements FlowerStateHandler<IceStateData> {

    public void freeze(FlowerBlock flowerBlock, long millis) {
//        var removeTime = System.currentTimeMillis() + millis;
//        var state = flowerBlock.<IceStateData>getState(FlowerStateKey.ICE);
//        if (state == null) {
//            state = new IceStateData(removeTime);
//        }
//        state.setRemoveTime(removeTime);
//
//        flowerBlock.setState(state);
//        flowerBlock.setUnderBlockState(state.getMaterial(), (byte) 0);
    }

    @Override
    public boolean supports(FlowerStateData stateData) {
        return stateData instanceof IceStateData;
    }

    @Override
    public void removeState(FlowerBlock flowerBlock, IceStateData stateData) {

    }

}
