package org.matswuuu.item;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Setter
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {
    final String name;
    final String localizedName;
    final String description;
    final String wordDescription;

    int index;
}
