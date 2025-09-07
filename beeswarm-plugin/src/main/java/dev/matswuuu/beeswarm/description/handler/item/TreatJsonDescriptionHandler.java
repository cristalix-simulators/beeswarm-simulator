package dev.matswuuu.beeswarm.description.handler.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class TreatJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(Treat.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var bond = jsonObject.get("bond").getAsInt();
        return List.of(I18n.of(I18N.BEESWARM_BOND, Utils.formatNumber(bond)));
    }

}
