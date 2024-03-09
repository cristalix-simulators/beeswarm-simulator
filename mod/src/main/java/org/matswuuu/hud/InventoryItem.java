package org.matswuuu.hud;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItem {
    String name;
    String localizedName;
    String amount;
    String description;
    String channel;

    boolean usable;

    public InventoryItem(String name, String localizedName, String amount, String description, String channel) {
        this.name = name;
        this.localizedName = localizedName;
        this.amount = amount;
        this.description = description;
        this.channel = channel;

        usable = channel.isEmpty();
    }
}
