package dev.matswuuu.beeswarm.user.mongo.converter.subscription;

import dev.matswuuu.beeswarm.perk.Perk;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
public class StringToSubscriptionConverter implements Converter<String, Perk> {

    @Override
    public Perk convert(@NotNull String source) {
        return new Perk(source);
    }

}
