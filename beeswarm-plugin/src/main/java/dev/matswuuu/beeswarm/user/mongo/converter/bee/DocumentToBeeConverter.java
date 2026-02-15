package dev.matswuuu.beeswarm.user.mongo.converter.bee;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class DocumentToBeeConverter implements Converter<Document, Bee> {

    EggManager eggManager;
    BeeService beeService;

    @Override
    public Bee convert(@NotNull Document source) {
        var beeType = eggManager.getBeeType(source.getString("beeType"));
        if (beeType == null) beeType = eggManager.getBeeType("basic");

        var bee = beeService.createBee(beeType);
        beeService.increaseBond(bee, source.get("bond", Number.class).longValue());
        bee.setGifted(source.getBoolean("gifted"));

        return bee;
    }

}
