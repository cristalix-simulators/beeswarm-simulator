package org.matswuuu.effect;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Map;

@Setter
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public class Effect {
    final String name;
    final Map<Stats, Double> buffs;
    final double duration;
    final int max;

    int amount = 0;
    long time = System.currentTimeMillis();
}
