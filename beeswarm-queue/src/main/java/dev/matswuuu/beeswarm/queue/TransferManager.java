package dev.matswuuu.beeswarm.queue;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import dev.matswuuu.beeswarm.queue.data.QueueData;
import dev.matswuuu.beeswarm.queue.data.ServerData;
import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.core.transfer.ITransferService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransferManager {

    Map<UUID, ServerData> backServerData = new ConcurrentHashMap<>();
    ITransferService transferService;
    PriorityQueue<QueueData> queueJoin;

    @Setter
    @NonFinal
    boolean queueBlocked;

    public TransferManager(ITransferService transferService) {
        this.transferService = transferService;
        var comparator = Comparator.comparingInt(QueueData::priority);
        this.queueJoin = new PriorityQueue<>(comparator.reversed());
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void joinTransferFromBack() {
        if (queueBlocked) return;

        for (var e : backServerData.entrySet())
            joinTransfer(e.getKey(), e.getValue());
    }

    @Scheduled(fixedRate = 2, timeUnit = TimeUnit.SECONDS)
    public void joinTransfer() {
        if (queueBlocked) return;

        var realms = IRealmService.get().getRealmsOfTypeAsList(Constants.REALM_TYPE).stream()
                .filter(realmInfo -> realmInfo.getStatus() == RealmStatus.WAITING_FOR_PLAYERS)
                .collect(Collectors.toList());
        if (realms.isEmpty()) return;

        var realmLimitQueue = realms.size() * 20;
        var limit = Math.max(20, Math.min(100, realmLimitQueue));

        var lists = pollQueue(limit);
        if (lists.isEmpty()) return;

        var uuids = lists.stream()
                .map(QueueData::uuid)
                .toList();
        joinTransfer(uuids, realms);
    }

    public void defaultJoin(Player player) {
        var uuid = player.getUniqueId();
        var properties = PlayerUtil.getEntity(player).g.properties;
        var keyRestart = "bss:restart";

        if (properties.containsKey(keyRestart)) {
            properties.get(keyRestart).stream()
                    .findFirst()
                    .ifPresent(propertyRestart -> {
                        var value = propertyRestart.getValue();
                        var serverData = new ServerData();
                        serverData.setRealmName(value);

                        backServerData.put(uuid, serverData);

                        String keyLocation = "sao:loc";
                        properties.get(keyLocation).stream()
                                .findFirst()
                                .ifPresent(propertyLocation -> serverData.setLocation(propertyLocation.getValue()));
                    });
            return;
        }

        String keyStaff = "group.staff";
        String keyDonate = "group.donate";

        if (properties.containsKey(keyStaff)) {
            Property property = properties.get(keyStaff).stream().findFirst().orElse(null);

            if (property != null) {
                String value = property.getValue();

                if (!value.equals("PLAYER")) {
                    IGroup group = IPermissionService.get().getGroup(value);
                    int priority = group.getPriority();

                    QueueData queueData = new QueueData(uuid, priority);
                    this.queueJoin.add(queueData);

                    return;
                }
            }
        }

        if (properties.containsKey(keyDonate)) {
            Property property = properties.get(keyDonate).stream().findFirst().orElse(null);

            if (property != null) {
                String value = property.getValue();

                IGroup group = IPermissionService.get().getGroup(value);
                int priority = group.getPriority();

                QueueData queueData = new QueueData(uuid, priority);
                this.queueJoin.add(queueData);

                return;
            }
        }

        //TODO
    }

    public void clearData(Player player) {
        var uuid = player.getUniqueId();
        queueJoin.removeIf(queueData -> queueData.uuid().equals(uuid));
        backServerData.remove(uuid);
    }

    private void joinTransfer(List<UUID> uuids, List<RealmInfo> realms) {
        if (uuids.isEmpty()) return;

        realms.sort(Comparator.comparingInt(RealmInfo::getCurrentPlayers));
        var realmGet = 0;

        var uuidsMaxSize = uuids.size();
        var realmMaxSize = realms.size();
        var chunks = Lists.partition(uuids, Math.max(1, uuidsMaxSize / realmMaxSize));

        var mapData = new HashMap<String, String>();
        mapData.put("bss:queue", "allow");

        for (var chunkUuids : chunks) {
            var realmId = realms.get(realmGet++).getRealmId();

            transferService.transferBatch(chunkUuids, realmId, mapData, null);
            if (realmGet >= realmMaxSize) realmGet = 0;
        }
    }

    private void joinTransfer(UUID uuid, ServerData serverData) {
        var realmId = RealmId.of(serverData.getRealmName());
        var realmInfo = IRealmService.get().getRealmById(realmId);
        if (realmInfo == null ||
                realmInfo.getStatus() != RealmStatus.WAITING_FOR_PLAYERS) return;

        var mapData = new HashMap<String, String>();
        mapData.put("bss:queue", "allow");

        var location = serverData.getLocation();
        if (location != null) mapData.put("bss:loc", location);

        transferService.transfer(uuid, realmId, mapData);
    }

    private Collection<QueueData> pollQueue(int limit) {
        var listQueue = new ArrayList<QueueData>();
        var queueSize = Math.min(queueJoin.size(), limit);

        for (int i = 0; i < queueSize; i++)
            listQueue.add(queueJoin.poll());

        return listQueue;
    }

}