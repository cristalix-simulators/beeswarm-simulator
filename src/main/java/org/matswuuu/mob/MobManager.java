package org.matswuuu.mob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.AbstractManager;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.utils.UserModTransfer;

@Singleton
public class MobManager implements AbstractManager {

    @Inject
    public MobManager() {
        UserModTransfer.registerUserChannel("bss:bb_intersects", (u, data) -> {
            val uuid = data.readUUID();
            val state = data.readBoolean();

            new UserIntersectEntityBBEvent(u, uuid, state).callEvent();
        });
    }

}
