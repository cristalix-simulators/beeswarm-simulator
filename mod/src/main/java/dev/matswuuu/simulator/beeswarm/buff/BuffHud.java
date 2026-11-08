package dev.matswuuu.simulator.beeswarm.buff;

import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleConsumer;

/**
 * The grid of active buffs in the top-right corner, above the quest HUD. Ported from the legacy
 * client's {@code EffectService}.
 */
public class BuffHud extends GridLayout {

    private static final double X = -16;
    private static final double Y = 16;
    private static final int COLUMNS = 6;
    private static final double SPACING = 4;
    private static final double BELOW_SPACING = 14;

    /**
     * key = buff name
     */
    private final Map<String, BuffHudElement> elements = new HashMap<>();

    /**
     * @param onHeightChange told how far the HUD below this one has to move down
     */
    public BuffHud(DoubleConsumer onHeightChange) {
        super(LayoutPriority.HORIZONTAL, 0, COLUMNS, SPACING);

        setPos(new V3(X, Y));
        setOriginAndAlign(Relative.TOP_RIGHT);
        setSkipRenderWhenPlayerListOpen(true);
        setSkipRenderWhenDebugInfoOpen(true);

        registerEvent(SocialsUpdateStateEvent.class,
                event -> setPosX(event.isMenuOpened() ? event.getOffset() : X));
        registerEvent(LayoutRescaleEvent.class,
                event -> onHeightChange.accept(getChildCount() > 0 ? getSize().getY() + BELOW_SPACING : 0));
    }

    public void apply(BuffHudPayload payload) {
        long clockOffset = payload.getServerTime() - System.currentTimeMillis();

        Set<String> names = new HashSet<>();
        for (BuffHudPayload.Entry entry : payload.getBuffs()) {
            names.add(entry.getName());
        }
        elements.keySet().retainAll(names);

        clearChildren();
        for (BuffHudPayload.Entry entry : payload.getBuffs()) {
            BuffHudElement element = elements.computeIfAbsent(entry.getName(), name -> new BuffHudElement());
            element.update(entry, clockOffset);
            addChild(element);
        }
    }

}
