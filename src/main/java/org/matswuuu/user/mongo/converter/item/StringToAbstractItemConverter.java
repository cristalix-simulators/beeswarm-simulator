package org.matswuuu.user.mongo.converter.item;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StringToAbstractItemConverter implements Converter<String, AbstractItem> {

    ItemService itemService;

    @Override
    public AbstractItem convert(@NotNull String source) {
        return itemService.getItem(source);
    }

}
