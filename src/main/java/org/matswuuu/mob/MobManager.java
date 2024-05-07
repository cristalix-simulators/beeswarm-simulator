package org.matswuuu.mob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.utils.UserModTransfer;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MobManager implements InitializableManager {

    @Override
    public void initialize() {
        UserModTransfer.registerUserChannel("bss:bb_intersects", (u, data) -> {
            val uuid = data.readUUID();
            val state = data.readBoolean();

            new UserIntersectEntityBBEvent(u, uuid, state).callEvent();
        });
    }

}
