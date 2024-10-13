package dev.matswuuu.beeswarm.field.task;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 20 * 3)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldBlockUpdaterTask implements Runnable {

    Map<String, Field> fields;

    @Override
    public void run() {
        for (var field : fields.values())
            for (var fb : field.getArea())
                fb.increase();
    }

}
