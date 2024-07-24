package dev.matswuuu.beeswarm.user.mongo;

import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Scheduler(period = 5 * 60 * 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserDataSaveTask implements Runnable {

    UserDataService userDataService;

    @SneakyThrows
    @Override
    public void run() {
        var users = userDataService.getOnlineUsers();
        for (var user : users)
            user.setTimeout(Instant.now().toEpochMilli());

        userDataService.saveAll(users);
    }

}
