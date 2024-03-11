package org.matswuuu.item.base.egg;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.ItemManager;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class EggManager {
    ItemManager itemManager;

//    public BeeType hatch(Egg egg) {
//        val types = Arrays.stream(BeeType.values())
//                .filter(b -> b.getRarity().equals(egg.getRarity()))
//                .collect(Collectors.toList());
//        // todo: choose random section from bee type yml file
//        val random = new Random();
//        return types.get(random.nextInt(types.size()));
//    }

}
