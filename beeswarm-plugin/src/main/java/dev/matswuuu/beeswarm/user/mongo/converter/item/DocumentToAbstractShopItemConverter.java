package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.item.ItemService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DocumentToAbstractShopItemConverter implements Converter<Document, EquipableItem> {

    ItemService itemService;

    @Override
    public EquipableItem convert(@NotNull Document source) {
        var name = source.getString("name");
        return (EquipableItem) itemService.deserializeItem(name);
    }

}
