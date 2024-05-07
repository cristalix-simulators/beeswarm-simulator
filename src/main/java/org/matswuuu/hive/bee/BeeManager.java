package org.matswuuu.hive.bee;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;

import java.util.Objects;
import java.util.TreeMap;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BeeManager implements InitializableManager {

    @Getter
    TreeMap<Long, Integer> bondPerLevel = new TreeMap<>();
    WorldsManager worldsManager;
    FieldManager fieldManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("hive/bond.json");
        var level = 1;
        for (val bond : jsonObject.get("bond").getAsJsonArray()) {
            bondPerLevel.put(bond.getAsLong(), level);
            level++;
        }

        UserModTransfer.registerUserChannel("bss:gather", this::gather);
    }

    public Bee createBee(User user, int index, JsonElement json) {
        if (index >= 50)
            throw new IllegalArgumentException("Bee index is out of range");
        val bee = GsonUtility.getGson(json, Bee.class);

        val bees = user.getBees();
        val previousBee = bees.get(index);
        if (previousBee != null)
            new UserModTransfer()
                    .writeUUID(previousBee.getUuid())
                    .send("bss:remove_bee", user);

        bees.put(index, bee);
        createEntity(user, index, bee);

        worldsManager.unlockWorldsGui(user);

        return bee;
    }

    private void createEntity(User user, int index, Bee bee) {
        val texture = Utils.getTexturedItemStack(bee.getName());

        new UserModTransfer()
                .writeUUID(bee.getUuid())
                .writeInt(index)
                .writeInt(bee.getDamage())
                .writeItem(texture)
                .send("bss:create_bee", user);
    }

    public Bee getBee(User user, int index) {
        return user.getBees().get(index);
    }

    public Bee getBee(User user, String name) {
        return user.getBees().values().stream()
                .filter(b -> (b != null) && b.getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(Bee bee, Treat treat, int amount) {
        val favoriteTreats = bee.getColor().getFavoriteTreats();

        if (treat.getName().equals("star_treat"))
            bee.setGifted(true);

        long bond = favoriteTreats.contains(treat.getName()) ? 50 : treat.getBond();
        increaseBond(bee, bond * amount);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        val bond = bee.getBond();

        val floorEntry = bondPerLevel.floorEntry(bond);
        bee.setLevel(floorEntry.getValue());

        val higherEntry = bondPerLevel.higherEntry(bond);
        if ((higherEntry != null) && (higherEntry.getKey() <= bond))
            bee.setLevel(higherEntry.getValue());

        bee.update();
    }

    public long getAverage(User user) {
        val bees = user.getBees();

        val beesAmount = bees.values().stream()
                .filter(Objects::nonNull)
                .count();

        var total = 0;
        for (val b : bees.values()) {
            if (b != null) total += b.getLevel();
        }

        return total / beesAmount;
    }

    private void gather(User user, UserModTransfer data) {
        val bee = getBee(user, data.readInt());
        val worldName = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val fb = fieldManager.getFlowerBlock(worldName, x, y, z);

        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(user, fb, pollen);
    }

}
