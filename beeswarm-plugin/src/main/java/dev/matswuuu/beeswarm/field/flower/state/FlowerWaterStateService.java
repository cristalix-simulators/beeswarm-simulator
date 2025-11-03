package dev.matswuuu.beeswarm.field.flower.state;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.IceStateData;
import dev.matswuuu.beeswarm.field.flower.data.WaterStateData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class FlowerWaterStateService implements FlowerStateHandler<WaterStateData> {

    final FlowerIceStateService iceStateService;

    boolean enabled = true;
    boolean instantFreeze;

    public void water(FlowerBlock flowerBlock, long millis) {
        if (!enabled) return;

        if (instantFreeze) {
            iceStateService.freeze(flowerBlock, millis);
            return;
        }

        var state = new WaterStateData(System.currentTimeMillis() + millis);
        flowerBlock.setState(state);
    }

    @Override
    public Class<? extends FlowerStateData> getTargetClass() {
        return WaterStateData.class;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeState(FlowerBlock flowerBlock, WaterStateData stateData) {
        var block = flowerBlock.getUnderBlock();
        flowerBlock.removeUnderBlockState(block.getType(), block.getData());
    }

}
