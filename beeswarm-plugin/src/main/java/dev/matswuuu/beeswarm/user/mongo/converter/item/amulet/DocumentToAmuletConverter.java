package dev.matswuuu.beeswarm.user.mongo.converter.item.amulet;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.item.amulet.AmuletManager;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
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
public class DocumentToAmuletConverter implements Converter<Document, Amulet> {

    AmuletManager amuletManager;

    @Override
    public Amulet convert(Document source) {
        var buffs = source.get("buffs", Document.class).entrySet().stream()
                .collect(Collectors.toMap(
                        e -> Stats.valueOf(e.getKey()),
                        e -> (Double) e.getValue()
                        ));

        return Amulet.builder()
                .name(source.getString("name"))
                .characteristics(ItemUtil.getCharacteristics(buffs, true))
                .amuletType(source.getString("amuletType"))
                .buffs(buffs)
                .build();
    }

}
