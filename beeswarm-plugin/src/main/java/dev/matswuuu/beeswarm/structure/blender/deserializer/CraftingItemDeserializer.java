package dev.matswuuu.beeswarm.structure.blender.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.structure.blender.CraftingItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.JsonComponent;
import org.springframework.context.annotation.Lazy;

import java.io.IOException;
import java.util.Map;

@JsonComponent
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class CraftingItemDeserializer extends JsonDeserializer<CraftingItem> {

    ItemService itemService;

    @Override
    public CraftingItem deserialize(JsonParser jsonParser,
                                    DeserializationContext context) throws IOException {
        ObjectMapper objectMapper = (ObjectMapper) jsonParser.getCodec();
        JsonNode jsonNode = objectMapper.readTree(jsonParser);

        var itemName = jsonNode.get("itemName").textValue();
        var json = itemService.getJson(itemName);
        Map<Stats, Double> buffs = json.has("buffs") ?
                objectMapper.convertValue(
                        objectMapper.readTree(json.get("buffs").toString()),
                        new TypeReference<>() {}) :
                Map.of();

        return new CraftingItem(
                itemName,
                ItemUtil.getCharacteristics(buffs, true),
                objectMapper.convertValue(jsonNode.get("price"), new TypeReference<>() {})
        );
    }

}
