package dev.matswuuu.beeswarm.shop;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractShop {

    String name;
    String localizedName;
    int beesRequired;

    protected AbstractShop(String name, int beesRequired) {
        this.name = name;
        this.localizedName = "beeswarm.shop." + name + ".localized-name";
        this.beesRequired = beesRequired;
    }

}
