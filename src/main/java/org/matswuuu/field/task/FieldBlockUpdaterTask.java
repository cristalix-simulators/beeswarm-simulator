package org.matswuuu.field.task;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.field.Field;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@RepeatingTask(period = 20 * 3)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FieldBlockUpdaterTask extends BukkitRunnable {

    List<Field> fields;

    @Override
    public void run() {
        for (var field : fields)
            for (var fb : field.getArea())
                fb.increase();
    }

}
