package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.SkullUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientBee implements EntityBee {

    final String name;
    final int index;

    long bond;
    boolean gifted;

    V3 target;
    boolean hidden;

    @Override
    public boolean isGifted() {
        return gifted;
    }

    @Override
    public V3 getPosition() {
        return new V3();
    }

    @Override
    public void setPosition(V3 v3) {

    }

    @Override
    public void setYaw(float v) {

    }

    @Override
    public void setPitch(float v) {

    }

    @Override
    public long getBond() {
        return bond;
    }

    public ItemStack getTexture() {
        val url = String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, name);
        return SkullUtil.createSkullWithSkin(url);
    }

}
