package org.matswuuu.user.mongo.converter.item;

import org.matswuuu.item.AbstractItem;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.stereotype.Component;
import ru.cristalix.core.data.PlayerDataService;

import java.util.Map;
import java.util.stream.Collectors;

@WritingConverter
@Component
public class AbstractItemToStringConverter implements Converter<AbstractItem, String> {

    @Override
    public String convert(AbstractItem source) {
        return source.getName();
    }

}
