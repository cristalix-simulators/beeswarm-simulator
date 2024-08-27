package dev.matswuuu.beeswarm.shop;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractShop {

    String name;
    String localizedName;
    int beesRequired;

    public static abstract class AbstractShopBuilder<C extends AbstractShop, B extends AbstractShopBuilder<C, B>> {

        public B name(String name) {
            this.name = name;
            this.localizedName = "beeswarm.shop." + name + ".localized-name";
            return self();
        }

    }

}
