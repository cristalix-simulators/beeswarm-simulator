package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DocumentToAbstractItemConverter implements Converter<Document, AbstractItem> {

    ItemService itemService;

    @Override
    public AbstractItem convert(Document source) {
        var name = source.getString("name");

        long amount;
        try {
            amount = source.get("amount", 1L);
        } catch (Exception e) {
            amount = source.getInteger("amount");
        }

        return itemService.deserializeItem(name).setAmount(amount);
    }

}
