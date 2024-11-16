package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.guide.UserReadGuideDialogueEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MobEffect;
import net.minecraft.server.v1_12_R1.MobEffectList;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEffect;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.potion.PotionEffectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.wada.Wada;

import java.util.List;
import java.util.stream.IntStream;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideService {

    List<GuideNPC> npcList;

    public void start(User user, int npcIndex) {
        var guideState = user.getGuideState();
        guideState.setCurrentNpc(npcIndex);
        guideState.setClickedNpc(false);

        var player = user.getPlayer();
        if (npcIndex == -1) {
            hide(player, npcList.size() - 1);
            return;
        }

        var previousIndex = npcIndex - 1;
        if (previousIndex >= 0) hide(player, previousIndex);

        var guideNPC = npcList.get(npcIndex);
        guideNPC.getMarker().show(player);
        guideNPC.getNpcEntity().send(player);
        guideNPC.getArrows().forEach(arrow -> arrow.send(player));
    }

    private void hide(Player player, int npcIndex) {
        var guideNPC = npcList.get(npcIndex);
        guideNPC.getMarker().hide(player);
        guideNPC.getNpcEntity().remove(player);
        guideNPC.getArrows().forEach(arrow -> arrow.remove(player));
    }

    private List<String> getMessages(int npcIndex, int branchIndex) {
        var guideNPC = npcList.get(npcIndex);
        var messagesAmount = guideNPC.getDialogue().get(branchIndex);
        return IntStream.range(0, messagesAmount)
                .mapToObj(index -> I18NPattern.GUIDE_DIALOG_PATTERN.formatted(
                        npcIndex, branchIndex, index))
                .toList();
    }

    public void openDialogue(Player player, int npcIndex, int branchIndex) {
        var messages = getMessages(npcIndex, branchIndex);

        var dialogueBuilder = Wada.get().getDialogModule().dialogBuilder()
                .title(I18N.BEESWARM_NPC_GUIDE_NAME)
                .focused(true)
                .timeOut(0)
                .closeOnEsc(true)
                .onAnswer(p -> new UserReadGuideDialogueEvent(
                        UserUtil.getUser(p), npcIndex, branchIndex).callEvent())
                .addDialog(messages.getFirst());

        for (int i = 1; i < messages.size(); i++)
            dialogueBuilder.addDialogAfterClick(messages.get(i));

        dialogueBuilder.build().send(player);
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var npcIndex = user.getGuideState().getCurrentNpc();
        start(user, npcIndex);
    }

}
