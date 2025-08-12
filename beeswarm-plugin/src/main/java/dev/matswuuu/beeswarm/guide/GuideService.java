package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.guide.configuration.GuideConfiguration;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.SoundUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.confimation.data.Confirmation;
import gg.cristalix.wada.component.dialog.data.Dialog;
import gg.cristalix.wada.component.dialog.data.DialogAnswer;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.patharrow.data.PathArrow;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Sound;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideService {

    GameWorldService gameWorldService;
    GuideConfiguration guideConfiguration;
    Wada wada;

    @Getter
    @NonFinal
    FlexibleNPC defaultNPC;

    private void initTarget(GuideStage stage) {
        var properties = stage.getTarget();
        if (properties == null) return;
        var wadaTarget = properties.getTarget();
        stage.setWadaTarget(wadaTarget);
    }

    private void initNpc(GuideStage stage) {
        var location = gameWorldService.getUniquePointLocation(stage.getLocation());
        var npc = FlexibleNPC.builder()
                .location(location)
                .customName(I18N.BEESWARM_NPC_GUIDE_NAME)
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/guide-skin"))
                .onPlayerRightClick((player, _) -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    openDialog(gamePlayer, stage);
                })
                .shouldHideInsteadOfRemove(true)
                .visibleWhenEmpty(false)
                .build();
        npc.setVisibleWhenEmpty(false);
        wada.getFlexibleNPCManager().add(npc);
        stage.setNpc(npc);
    }

    private void initPathArrow(GuideStage stage) {
        var location = gameWorldService.getUniquePointLocation(stage.getLocation());
        var pathArrow = PathArrow.builder()
                .color(Palette.YELLOW)
                .endLocation(location)
                .build();
        stage.setPathArrow(pathArrow);
    }

    @PostConstruct
    public void init() {
        for (var stage : guideConfiguration.getStages()) {
            initTarget(stage);
            initNpc(stage);
            initPathArrow(stage);
        }

        var dialog = Dialog.builder()
                .focused(true)
                .addDialogLine(I18N.BEESWARM_GUIDE_START_TEXT)
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_GUIDE_START_CONFIRM)
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    start(gamePlayer, 0);

                                    defaultNPC.removeWhoCanView(player);
                                    defaultNPC.remove(player);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_GUIDE_START_DECLINE)
                                .onPlayerChoice(player -> wada.getDialogManager().remove(player))
                                .build()
                )
                .build();

        var location = gameWorldService.getUniquePointLocation("guide-default");
        defaultNPC = FlexibleNPC.builder()
                .location(location)
                .customName(I18N.BEESWARM_NPC_GUIDE_NAME)
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/guide-skin"))
                .onPlayerRightClick((player, _) -> wada.getDialogManager().show(dialog, player))
                .shouldHideInsteadOfRemove(true)
                .visibleWhenEmpty(false)
                .build();
        wada.getFlexibleNPCManager().add(defaultNPC);
    }

    private String getKey(int stageIndex, int targetIndex) {
        return "%s-%s".formatted(stageIndex, targetIndex);
    }

    private void hide(User gamePlayer) {
        var player = gamePlayer.getPlayer();
        wada.getTargetView().remove(player);

        var guideState = gamePlayer.getGuideState();
        var index = guideState.getIndex();
        if (index == -1) {
            defaultNPC.addWhoCanView(player);
            defaultNPC.send(player);
            return;
        }

        var stage = guideConfiguration.getStages().get(index);

        var npc = stage.getNpc();
        npc.removeWhoCanView(player);
        npc.remove(player);
    }

    private void skipGuide(User gamePlayer) {
        var player = gamePlayer.getPlayer();
        var confirmation = Confirmation.builder()
                .message(I18N.BEESWARM_GUIDE_SKIP_CONFIRM)
                .backgroundColor(Palette.GRAY_DARK)
                .onPlayerChoice(skip -> {
                    if (!skip) return;
                    hide(gamePlayer);
                    gamePlayer.getGuideState().setIndex(-1);
                    defaultNPC.addWhoCanView(player);
                    defaultNPC.send(player);
                })
                .build();
        wada.getConfirmationDialog().show(confirmation, player);
    }

    public void start(User gamePlayer, int index) {
        var player = gamePlayer.getPlayer();

        var guideStage = guideConfiguration.getStages().get(index);
        var guideState = gamePlayer.getGuideState();

        if (guideState.getIndex() != index) { // Hide previous stage
            hide(gamePlayer);
            guideState.setTalked(false);
            guideState.setIndex(index);
            guideState.getProgressMap().clear();
        }

        var npc = guideStage.getNpc();
        npc.addWhoCanView(player);
        npc.send(player);

        if (guideState.isTalked()) { // If index == current stage index
            showTarget(gamePlayer);
        } else {
            var pathArrow = guideStage.getPathArrow();
            wada.getPathArrowManager().show(pathArrow, player);
        }

        SoundUtil.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
    }

    public void progress(User gamePlayer, int targetIndex, int progress) {
        var guideState = gamePlayer.getGuideState();
        var index = guideState.getIndex();
        var guideStage = guideConfiguration.getStages().get(index);

        var target = guideStage.getWadaTarget();
        if (target == null) return;

        var progressMap = guideState.getProgressMap();

        var key = getKey(index, targetIndex);
        var totalProgress = progressMap.merge(key, progress, Integer::sum);
        var info = target.getTargets().get(targetIndex);
        wada.getTargetView().setProgress(info, totalProgress, gamePlayer.getPlayer());

        // Check if all requirements are done
        var properties = guideStage.getTarget().getTargets();
        var infos = target.getTargets();
        for (var i = 0; i < infos.size(); i++) {
            var k = getKey(index, i);
            var p = progressMap.getOrDefault(k, 0);
            var required = properties.get(i).getRequired();
            if (p < required) return;
        }

        var nextIndex = index + 1;
        if (nextIndex < guideConfiguration.getStages().size()) {
            start(gamePlayer, nextIndex);
        }
    }

    private void showTarget(User gamePlayer) {
        var guideState = gamePlayer.getGuideState();
        var index = guideState.getIndex();
        var guideStage = guideConfiguration.getStages().get(index);

        var player = gamePlayer.getPlayer();

        var target = guideStage.getWadaTarget();
        if (target != null) {
            var targetView = wada.getTargetView();
            targetView.show(target, player);

            var targets = target.getTargets();
            for (var i = 0; i < targets.size(); i++) {
                var key = getKey(index, i);
                var progress = guideState.getProgressMap().getOrDefault(key, 0);
                if (progress == 0) continue;

                var info = targets.get(i);
                targetView.setProgress(info, progress, player);
            }
        }
    }

    public void openDialog(User gamePlayer, GuideStage stage) {
        var dialogs = stage.getDialogues();
        var dialog = Dialog.builder()
                .focused(true)
                .addDialogLine(dialogs.getFirst())
                .addPostClickDialogLine(dialogs.subList(1, dialogs.size() - 1).toArray(String[]::new))
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_GUIDE_CONTINUE)
                                .onPlayerChoice(p -> {
                                    wada.getDialogManager().remove(p);

                                    var index = guideConfiguration.getStages().indexOf(stage);
                                    if (index == 7) {
                                        hide(gamePlayer);
                                        gamePlayer.getGuideState().setIndex(-1);
                                    }
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_GUIDE_SKIP)
                                .onPlayerChoice(_ -> skipGuide(gamePlayer))
                                .build()
                )
                .build();
        var player = gamePlayer.getPlayer();
        wada.getDialogManager().show(dialog, player);

        var guideState = gamePlayer.getGuideState();
        if (!guideState.isTalked()) {
            guideState.setTalked(true);
            showTarget(gamePlayer);
            var pathArrow = stage.getPathArrow();
            wada.getPathArrowManager().remove(pathArrow, player);
        }
    }

}
