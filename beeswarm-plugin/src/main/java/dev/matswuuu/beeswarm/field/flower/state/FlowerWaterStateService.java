package dev.matswuuu.beeswarm.field.flower.state;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.WaterStateData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerWaterStateService implements FlowerStateHandler<WaterStateData> {

    public void water(FlowerBlock flowerBlock, long millis) {
//        var state = new WaterStateData(System.currentTimeMillis() + millis);
//        flowerBlock.setState(state);
//        flowerBlock.setUnderBlockState(WaterStateData.MATERIAL, WaterStateData.DATA);
    }

    @Override
    public boolean supports(FlowerStateData stateData) {
        return stateData instanceof WaterStateData;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeState(FlowerBlock flowerBlock, WaterStateData stateData) {
        var block = flowerBlock.getUnderBlock();
        if (block.getType() == WaterStateData.MATERIAL &&
                block.getData() == WaterStateData.DATA) {
            flowerBlock.restoreUnderBlockState();
        }
    }

}
