package dev.matswuuu.beeswarm.user.mongo.converter.subscription;

import dev.matswuuu.beeswarm.perk.Perk;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class SubscriptionToStringConverter implements Converter<Perk, String> {

    @Override
    public String convert(Perk source) {
        return source.name();
    }

}
