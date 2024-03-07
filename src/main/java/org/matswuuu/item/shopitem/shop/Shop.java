package org.matswuuu.item.shopitem.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.structures.LocationWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Shop {
    String name;
    String localizedName;
    LocationWorld world;
    int[] loc;
    UUID uuid;
    List<ShopItem> items = new ArrayList<>();
}
