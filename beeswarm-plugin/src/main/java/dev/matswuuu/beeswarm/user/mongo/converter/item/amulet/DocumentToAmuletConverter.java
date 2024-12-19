package dev.matswuuu.beeswarm.user.mongo.converter.item.amulet;

import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@ReadingConverter
@Component
public class DocumentToAmuletConverter implements Converter<Document, Amulet> {

    @Override
    public Amulet convert(Document source) {
        var buffs = source.get("buffs", Document.class).entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> ((Number) e.getValue()).floatValue()
                ));

        return Amulet.builder()
                .name(source.getString("name"))
                .amuletType(source.getString("amuletType"))
                .buffs(buffs)
                .build();
    }

}
