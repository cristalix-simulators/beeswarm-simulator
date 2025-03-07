package dev.matswuuu.beeswarm.handler.description.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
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
