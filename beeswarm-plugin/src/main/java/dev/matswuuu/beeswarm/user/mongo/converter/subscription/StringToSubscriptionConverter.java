package dev.matswuuu.beeswarm.user.mongo.converter.subscription;

import dev.matswuuu.beeswarm.invoice.subscription.Subscription;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
public class StringToSubscriptionConverter implements Converter<String, Subscription> {

    @Override
    public Subscription convert(@NotNull String source) {
        return new Subscription(source);
    }

}
