package dev.matswuuu.beeswarm.hud.effect.element;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.util.TextUtil;
import lombok.*;
import lombok.experimental.Accessors;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.math.V3;

import java.util.*;
import java.util.stream.Collectors;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectElement extends CarvedRectangle {

    Map<UUID, EffectContainer> effects = new HashMap<>();

    final Text amountText;

    long start;
    long end;
    double progress = 1;
    
    public EffectElement(String texture) {
        amountText = new Text()
                .setPos(new V3(8, 8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val image = new Image()
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(amountText);
        ImageUtil.setTexture(image, texture);

        setCarveSize(2);
        setSize(new V3(44, 44));
        setColor(Palette.BLACK_62);
        addChild(image);
        setInteractive(true);

        registerEvents();
    }

    private String getFullName(Collection<EffectContainer> effects) {
        return effects.stream()
                .sorted(Comparator.comparingLong(EffectContainer::getEnd))
                .map(effect -> TextUtil.getLocalizedText(effect.getLocalizedName()))
                .distinct()
                .collect(Collectors.joining(",\n"));
    }

    private List<String> getBuffs(Collection<EffectContainer> effects) {
        val buffs = new HashMap<String, Stat>();

        for (val container : effects) {
            for (val e : container.getBuffs().entrySet()) {
                val statName = e.getKey();
                val stat = e.getValue();
                buffs.computeIfAbsent(statName, k -> stat.copy().setValue(0)).sum(stat.multipliedValue());
            }

            if (container instanceof FieldEffectContainer) {
                val fieldContainer = (FieldEffectContainer) container;
                for (val e : fieldContainer.getFieldBuffs().entrySet()) {
                    val statName = e.getKey();
                    val stat = e.getValue();
                    buffs.computeIfAbsent(statName, k -> stat.copy().setValue(0)).sum(stat.multipliedValue());
                }
            }
        }

        return buffs.values().stream()
                .map(Stat::getI18n)
                .collect(Collectors.toList());
    }

    private void registerEvents() {
        registerEvent(PreRenderEvent.class, event -> {
            val outlineColor = Palette.RED.lerpHSB(Palette.GREEN, progress);
            setOutlineColor(outlineColor.setAlpha(1));

            if (!isHover || !Enginex.getGameSettings().isChatScreenOpened()) return;

            var timeLeft = end - TimeUtil.millis();
            timeLeft = timeLeft <= 1_000 ? 1_000 : timeLeft;
            val stringTimeLeft = TimeFormatter.ofMilliseconds(timeLeft)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get("\uE0C4 ");

            val effects = getEffects();
            ItemTooltip.update(getFullName(effects), getBuffs(effects), stringTimeLeft);
        });
    }

    public void update() {
        val imminentEffect = getImminentEffect();
        if (imminentEffect == null) return; // If last container was removed3

        this.start = imminentEffect.getStart();
        this.end = (long) (start + imminentEffect.getDuration());
        this.progress = 1;

        val amount = effects.size();
        amountText.setValue(amount > 1 ? String.valueOf(amount) : "");
    }

    public void addEffect(EffectContainer effect) {
        effects.put(effect.getId(), effect);
        update();
    }

    public void removeEffect(UUID effectId) {
        effects.remove(effectId);
        update();
    }

    public Collection<EffectContainer> getEffects() {
        return effects.values();
    }

    public EffectContainer getImminentEffect() {
        var current = TimeUtil.millis();
        return effects.values().stream()
                .min(Comparator.comparing(c -> c.getStart() + c.getDuration() - current))
                .orElse(null);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);
        val current = System.currentTimeMillis();
        val dif1 = end - start;
        val dif2 = end - (double) current;
        val needProgress = Math.min(Math.max(dif2 / dif1, 0), 1);
        progress = MathUtil.lerp(progress, needProgress, 0.45 * partialTicks);
    }

}
