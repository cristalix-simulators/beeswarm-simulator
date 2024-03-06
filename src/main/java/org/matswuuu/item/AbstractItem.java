package org.matswuuu.item;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractItem {
    String name;
    String localizedName;
    String description;
    String wordDescription;
}
