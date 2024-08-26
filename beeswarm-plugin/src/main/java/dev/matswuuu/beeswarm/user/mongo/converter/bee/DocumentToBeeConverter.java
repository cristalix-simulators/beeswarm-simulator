package dev.matswuuu.beeswarm.user.mongo.converter.bee;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DocumentToBeeConverter implements Converter<Document, Bee> {

    EggManager eggManager;
    BeeService beeService;

    @Override
    public Bee convert(@NotNull Document source) {
        var beeTypeName = source.getString("beeType");
        var index = source.getInteger("index");
        var bond = source.getLong("bond");
        var gifted = source.getBoolean("gifted");

        var beeType = eggManager.getBeeType(beeTypeName);
        var bee = beeService.createBee(beeType, index);
        beeService.increaseBond(bee, bond);
        bee.setGifted(gifted);

        return bee;
    }

}
