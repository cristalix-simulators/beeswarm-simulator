package dev.matswuuu.beeswarm.mod.screen.glossary;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.ArrayList;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryBeeManager implements Manager {

    BeeService beeService;
    GlossaryService glossaryService;

    @NonFinal
    BeeGlossaryPage beePage;

    @Override
    public void initialize() {
        beePage = new BeeGlossaryPage(beeService.getBeeDataMap());
        glossaryService.addPage(beePage);
    }

}
