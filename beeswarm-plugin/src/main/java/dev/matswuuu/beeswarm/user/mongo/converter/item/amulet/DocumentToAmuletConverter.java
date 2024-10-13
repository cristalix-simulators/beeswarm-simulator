package dev.matswuuu.beeswarm.user.mongo.converter.item.amulet;

import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@ReadingConverter
@Component
public class DocumentToAmuletConverter implements Converter<Document, Amulet> {

    @Override
    public Amulet convert(Document source) {
        var buffs = source.get("buffs", Document.class).entrySet().stream()
                .collect(Collectors.toMap(
                        e -> Stats.valueOf(e.getKey()),
                        e -> ((Double) e.getValue()).floatValue()
                        ));

        return Amulet.builder()
                .name(source.getString("name"))
                .characteristics(ItemUtil.getCharacteristics(buffs, true))
                .amuletType(source.getString("amuletType"))
                .buffs(buffs)
                .build();
    }

}
