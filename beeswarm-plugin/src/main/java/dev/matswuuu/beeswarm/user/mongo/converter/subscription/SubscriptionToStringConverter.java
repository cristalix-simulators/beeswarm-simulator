package dev.matswuuu.beeswarm.user.mongo.converter.subscription;

import dev.matswuuu.beeswarm.invoice.subscription.Subscription;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class SubscriptionToStringConverter implements Converter<Subscription, String> {

    @Override
    public String convert(Subscription source) {
        return source.getName();
    }

}
