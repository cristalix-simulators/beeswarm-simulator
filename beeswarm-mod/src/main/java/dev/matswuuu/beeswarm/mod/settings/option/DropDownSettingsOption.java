package dev.matswuuu.beeswarm.mod.settings.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.screen.inventory.control.SettingsScrollView;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.element.ScrollViewLayoutElementHiddenEvent;
import gg.cristalix.enginex.event.element.ToggleUpdateEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DropDownSettingsOption extends SettingsOption {

    DropDownList dropDownList;

    public DropDownSettingsOption(String name, List<String> names) {
        super(name);
        // Все это используется, чтобы правильно рендерился
        // открытый список в скролле. Причина - скролл
        // использует ножницы, которые обрезают открытый лист,
        // если он выход за границы скролла
        this.dropDownList = new DropDownList(names){
            @Override
            public void collapse() {
                if (!isExpanded) return;

                for (AbstractElement<?> element : scrollView.getChildren()) {
                    element.setInteractive(false);
                }

                Animation.play(arrow, "rotate", 0.13, Animation.DEFAULT_OUT_ANIMATION, (element, progress) -> arrow.setRotationZ(-180 + 180 * progress));
                Animation.play(mask, "play", 0.13, Animation.DEFAULT_OUT_ANIMATION, (element, progress) -> {
                    double sizeY = scrollView.getSize().getY();
                    mask.setSizeY(8 + sizeY - sizeY * progress);
                }).onComplete(element -> {
                    element.setEnabled(false);
                    setInteractive(true);
                    isExpanded = false;
                });
            }
        };
        dropDownList.registerEvent(PreRenderEvent.class, event -> {
            if (dropDownList.isExpanded()) GLUtils.disableScissor();
        });

        dropDownList.registerEvent(DropDownListSelectEvent.class, event ->
                new SettingsOptionValueChangedEvent<>(this).call()
        );
    }

    @Override
    public AbstractElement<?> getElement() {
        return dropDownList;
    }

    @Override
    public JsonElement getValue() {
        val index = dropDownList.getSelected().getIndex();
        return new JsonPrimitive(index);
    }

    @Override
    public void setValue(JsonElement value) {
        var index = value.getAsInt();
        if (index >= dropDownList.getElements().length) {
            index = 0;
        }
        dropDownList.setSelected(index);
    }

}
