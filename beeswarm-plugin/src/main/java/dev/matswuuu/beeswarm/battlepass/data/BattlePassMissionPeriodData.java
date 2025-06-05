package dev.matswuuu.beeswarm.battlepass.data;

import com.google.gson.annotations.Expose;
import dev.matswuuu.beeswarm.battlepass.BattlePassUpdatePeriod;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMissionPeriodData extends BattlePassMissionPeriod {

    @Expose
    BattlePassUpdatePeriod updatePeriod;

    public BattlePassMissionPeriodData setUpdatePeriod(BattlePassUpdatePeriod updatePeriod) {
        this.updatePeriod = updatePeriod;
        setText(updatePeriod.localizedName());
        var update = updatePeriod.getTime().toMillis();
        if (update > 0) setUpdateTime(System.currentTimeMillis() + update);
        return this;
    }

}
