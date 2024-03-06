package org.matswuuu.item.shopitem.shop;

import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;

import java.util.HashMap;
import java.util.Map;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ShopManager {

}
