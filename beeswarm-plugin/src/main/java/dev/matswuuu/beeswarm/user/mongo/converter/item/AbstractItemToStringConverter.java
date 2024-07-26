package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.PropertyValueConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class AbstractItemToStringConverter implements Converter<AbstractItem, String> {

    @Override
    public String convert(AbstractItem source) {
        return source.getName();
    }

}
