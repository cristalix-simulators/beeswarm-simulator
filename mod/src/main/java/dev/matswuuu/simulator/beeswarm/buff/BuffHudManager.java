package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.Mod;
import dev.matswuuu.simulator.element.HudService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.quest.QuestMenuManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.Overlay;

/**
 * Shows the {@link BuffHud} and feeds it the {@link BuffHudPayload} the server sends through the
 * HUD updates, moving the quest HUD down below it. The HUD is hidden while notifications are shown.
 */
public class BuffHudManager implements Bean {

    @Override
    public void init() {
        QuestMenuManager questMenuManager = Mod.get().getBean(QuestMenuManager.class);
        BuffHud buffHud = new BuffHud(questMenuManager::setHudOffsetY);

        // Payloads may arrive off the main thread, which owns the elements.
        Mod.get().getBean(HudService.class).registerHudUpdater(BuffHudPayload.KEY, BuffHudPayload.class,
                payload -> Enginex.getMinecraft().execute(() -> buffHud.apply(payload)));

        // Notifications are shown in the same corner. The listener is also called right away, on this
        // thread.
        Mod.get().getBean(NotificationService.class).addVisibilityListener(notificationsVisible ->
                Enginex.getMinecraft().execute(() -> buffHud.setEnabled(!notificationsVisible)));

        // init() runs on the mod's background load thread, and Overlay is main-thread owned.
        Enginex.getMinecraft().execute(() -> Overlay.add(buffHud));
    }

}
