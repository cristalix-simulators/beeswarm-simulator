package org.matswuuu.mob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.events.mob.PlayerIntersectsEntityBBEvent;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
public class MobManager {
    @Inject
    public MobManager() {
        ModTransfer.registerChannel("bss:bb_intersects", (p, data) -> {
            val uuid = data.readUUID();
            val state = data.readBoolean();

            new PlayerIntersectsEntityBBEvent(p, uuid, state).callEvent();
        });
    }
}
