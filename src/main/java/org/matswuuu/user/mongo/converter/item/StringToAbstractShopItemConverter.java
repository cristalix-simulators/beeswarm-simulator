package org.matswuuu.user.mongo.converter.item;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StringToAbstractShopItemConverter implements Converter<String, AbstractShopItem> {

    ItemService itemService;

    @Override
    public AbstractShopItem convert(@NotNull String source) {
        return (AbstractShopItem) itemService.getItem(source);
    }

}
