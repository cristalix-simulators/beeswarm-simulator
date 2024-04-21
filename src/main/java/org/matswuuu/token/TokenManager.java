package org.matswuuu.token;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenManager {
    Map<UUID, AbstractToken> active = new HashMap<>();

    @Inject
    public TokenManager(FieldManager fieldManager) {
        ModTransfer.registerChannel("bss:collect_token", (p, data) -> {
            val tokenUuid = data.readUUID();
            val ownerUuid = data.readUUID();
            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();

            val loc = new Location(p.getWorld(), x, y, z);
            val fb = fieldManager.getFlowerBlock(loc.getBlock());

            new ModTransfer()
                    .writeUUID(tokenUuid)
                    .send("bss:remove_token");

            new PlayerCollectTokenEvent(p.getPlayer(), ownerUuid, active.get(tokenUuid), fb).callEvent();
        });

        ModTransfer.registerChannel("bss:token_despawn", (_, data) -> {
            val tokenUuid = data.readUUID();

            active.remove(tokenUuid);
        });
    }

    public void put(UUID uuid, AbstractToken token) {
        active.put(uuid, token);
    }
}
