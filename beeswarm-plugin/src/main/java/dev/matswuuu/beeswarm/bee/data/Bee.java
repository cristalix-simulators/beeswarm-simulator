package dev.matswuuu.beeswarm.bee.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class Bee implements EntityBee {

    BeeType beeType;
    Map<String, AbstractAbility> abilities;

    long bond;
    boolean gifted;

    V3 prevPosition;
    V3 position;
    V3 target;
    float yaw;
    float pitch;

    public String getFullName() {
        var giftedText = gifted ? I18N.BEESWARM_BEE_GIFTED : I18N.BEESWARM_BEE_UNGIFTED;
        return I18n.of(I18N.BEESWARM_BEE_FULL_NAME,
                giftedText, beeType.localizedName());
    }

    public int getLevel() {
        return BeeUtil.getBeeLevel(bond);
    }

    @Override
    public V3 getPrevPosition() {
        return prevPosition;
    }

    @Override
    public void setPrevPosition(V3 prevPosition) {
        this.prevPosition = prevPosition;
    }

    public int getGatherAmount() {
        return BeeUtil.getGather(this, beeType.getGatherAmount());
    }

    public int getProductionAmount() {
        return BeeUtil.getProduction(this, beeType.getProductionAmount());
    }

    public int getDamage() {
        return BeeUtil.getDamage(this, beeType.getDamage());
    }

    @Override
    public boolean isGifted() {
        return gifted;
    }

    @Override
    public long getBond() {
        if (bond < 0) bond = Long.MAX_VALUE;
        return bond;
    }

    @Override
    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    @Override
    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public Location getLocation(World world) {
        return new Location(world, position.getX(), position.getY(), position.getZ(), yaw, pitch);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Color {
        COLORLESS(ItemName.SUNFLOWER_SEED, ItemName.PINEAPPLE),
        BLUE(ItemName.BLUEBERRY),
        RED(ItemName.STRAWBERRY);

        String name;
        List<String> favoriteTreats;

        Color(String... favoriteTreats) {
            this.name = I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN.formatted(toString().toLowerCase());
            this.favoriteTreats = List.of(favoriteTreats);
        }
    }

}
