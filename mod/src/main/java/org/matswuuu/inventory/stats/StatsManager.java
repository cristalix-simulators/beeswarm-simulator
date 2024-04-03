package org.matswuuu.inventory.stats;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;

import java.text.DecimalFormat;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatsManager {
    Map<Integer, Stat> statsMap = new HashMap<>();

    public StatsManager() {
        ModTransfer.registerChannel("bss:add_stats", this::addStats);
        ModTransfer.registerChannel("bss:update_stat", this::updateStat);
    }

    private void addStats(ModTransfer data) {
        while (data.isReadable()) {
            val index = data.readInt();
            val statName = data.readString();
            val percent = data.readDouble();

            val df = new DecimalFormat("#.##");

            statsMap.put(index, new Stat(index, statName, Double.parseDouble(df.format(percent))));
        }
    }

    private void updateStat(ModTransfer data) {
        val index = data.readInt();
        val percent = data.readDouble();

        statsMap.get(index).setValue(percent);
    }

    public List<Stat> getStats() {
        val stats = new ArrayList<>(statsMap.values());

        val comparator = Comparator.comparing(o -> ((Stat) o).getIndex());
        stats.sort(comparator);

        return stats;
    }
}
