package org.matswuuu.item.special.jellybeans;

import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;

import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class JellyBeans extends AbstractItem implements UsableItem {

    int amount;
    Set<Bean> beans;
    Bean sharingBonusBean;

    public JellyBeans(String name, String localizedName, String description, int amount,
                      Set<Bean> beans, Bean sharingBonusBean) {
        super(name, localizedName, description);
        this.amount = amount;
        this.beans = beans;
        this.sharingBonusBean = sharingBonusBean;
    }

}
