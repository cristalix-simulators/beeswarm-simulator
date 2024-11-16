package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.glossary.bee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityPanel;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeGiftedBonusElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeManager;
import dev.matswuuu.beeswarm.mod.utils.SkullUtil;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ItemRender;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.json.JsonContext;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeElementReader implements ByteBufReader<GlossaryBeeElement> {

    @AutowiredBean
    GlossaryBeeManager glossaryBeeManager;

    JsonContext jsonContext;

    public BeeElementReader(GlossaryBeeManager glossaryBeeManager) {
        this.glossaryBeeManager = glossaryBeeManager;
        jsonContext = glossaryBeeManager.getContext();
    }

    @Override
    public Class<?> getType() {
        return GlossaryBeeElement.class;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public GlossaryBeeElement read(ByteBufReadContext context, AdvancedByteBuf data) {
        val jsonSerializer = Enginex.getJsonSerializer();
        val beeElement = (GlossaryBeeElement) jsonSerializer
                .fromJson("ui/glossary/bee/glossary-bee-element-bee.json", jsonContext);

        val beeName = data.readString();
        beeElement.getElementById("bee-icon-image", Image.class)
                .setTexture(String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, beeName));

        var localizedBeeName = String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, beeName);
        localizedBeeName = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(localizedBeeName);
        localizedBeeName = "§l" + localizedBeeName.replaceAll("§.", "").toUpperCase();

        val beeNameText = beeElement.getElementById("bee-name-text", Text.class).setValue(localizedBeeName);
        beeNameText.setPosY(beeNameText.getLines().length == 1 ? 20 : 8);

        val characteristicsLayout = beeElement.getElementById("characteristics-layout");
        characteristicsLayout.addChild(new GlossaryBeeElement.DescriptionElement(
                I18N.BEESWARM_BEE_HIVE_COLOR, data.readString())
        );
        characteristicsLayout.addChild(new GlossaryBeeElement.DescriptionElement(
                I18N.BEESWARM_BEE_HIVE_RARITY, data.readString())
        );
        characteristicsLayout.addChild(new GlossaryBeeElement.DescriptionElement(
                I18N.BEESWARM_BEE_HIVE_MAX_DAMAGE, data.readInt())
        );
        characteristicsLayout.addChild(new GlossaryBeeElement.DescriptionElement(
                I18N.BEESWARM_BEE_HIVE_MAX_GATHER_AMOUNT, data.readInt())
        );
        characteristicsLayout.addChild(new GlossaryBeeElement.DescriptionElement(
                I18N.BEESWARM_BEE_HIVE_MAX_PRODUCTION_AMOUNT, data.readInt())
        );

        val skull = SkullUtil.createSkullWithSkin(String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, beeName));
        beeElement.getElementById("bee-item-render", ItemRender.class).setItem(skull);

        val giftedBonusElement = (GlossaryBeeGiftedBonusElement) jsonSerializer
                .fromJson("ui/glossary/bee/glossary-bee-element-gifted-bonus.json", jsonContext);
        giftedBonusElement.setCharacteristics(data.readStringList()).rescale();
        beeElement.addAbility(giftedBonusElement);

        val abilityElement = (GlossaryBeeAbilityPanel) Enginex.getJsonSerializer()
                .fromJson("ui/glossary/bee/glossary-bee-element-ability-panel.json", jsonContext);
        beeElement.addAbility(abilityElement);

        val abilities = context.readCollection(data, GlossaryBeeAbilityPanel.Element.class);
        if (abilities.isEmpty()) {
            abilityElement.getElementById("no-abilities-text").setEnabled(true);
        } else {
            for (val ability : abilities)
                abilityElement.addElement(ability);
        }

        return beeElement;
    }

}
