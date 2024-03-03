package org.matswuuu.item;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.val;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Getter
@AllArgsConstructor
public abstract class AbstractItem {
    protected final String name;
    protected final String texture;
    protected final String description;
    protected final String wordDescription;
}
