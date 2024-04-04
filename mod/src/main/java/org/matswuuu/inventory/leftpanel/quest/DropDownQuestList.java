package org.matswuuu.inventory.leftpanel.quest;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DropDownQuestList extends GridLayout {
    List<DropDownQuestElement> requirementElements;
    Image arrow = (Image) new Image("enginex:textures/drop_down_arrow")
            .setOrigin(Relative.CENTER)
            .setAlign(Relative.RIGHT)
            .setPos(new V3(-20, 0))
            .setSize(new V3(16, 16))
            .setRotation(new V3(0, 0, 180));

    public DropDownQuestList(String name, List<DropDownQuestElement> requirementElements) {
        super(LayoutPriority.HORIZONTAL, 1, requirementElements.size(), 10, 10);
        this.requirementElements = requirementElements;

        for (val q : requirementElements)
            addChild(q);
    }

//    protected final Image arrow;
//    protected final Text selectedElementText;
//    protected final Mask mask;
//    protected final Rectangle maskOutlineHider;
//    protected final VerticalScrollView<VerticalLayout> scrollView;
//    protected boolean isExpanded;
//    protected Color baseColor, hoverColor;
//    protected ru.cristalix.enginex.element.DropDownList.DropDownElement selectedElement;
//    protected List<BiConsumer<ru.cristalix.enginex.element.DropDownList, ru.cristalix.enginex.element.DropDownList.DropDownElement>> onSelectListeners;
//
//    public DropDown(Color color, String... list) {
//        mask = (Mask) new Mask()
//                .setCarveCorners(false, false, true, true)
//                .setOrigin(new V3(0.5, 0))
//                .setAlign(new V3(0.5, 1))
//                .setColor(Palette.BLUE.alpha(0.62))
//                .setSize(new V3(197, 0))
//                .setEnabled(false)
//                .setPos(new V3(0, -6))
//                .setRenderLayer(1);
//
//        addChild(mask);
//
//        maskOutlineHider = new Rectangle();
//        maskOutlineHider.setOriginAndAlign(Relative.TOP)
//                .setPos(new V3(0, -1))
//                .setSize(new V3(193, 4))
//                .setColor(Palette.BLUE.alpha(0.62));
//        mask.addChild(maskOutlineHider);
//
//        addChild(arrow);
//
//        selectedElementText = (Text) new Text()
//                .setOriginAndAlign(Relative.LEFT)
//                .setPos(new V3(12, 0));
//        addChild(selectedElementText);
//
//        scrollView = new VerticalScrollView<>(VerticalLayout.class);
//        scrollView.setDisableBarOnInactive(true)
//                .setOriginAndAlign(Relative.TOP)
//                .setPos(new V3(0, 6));
//        scrollView.getLayout()
//                .setSpacing(0)
//                .setOriginAndAlign(Relative.TOP);
//
//        scrollView.getBar()
//                .setColor(Palette.BLACK.alpha(0.28))
//                .getPos().setX(-12);
//        mask.addChild(scrollView);
//
//        setElements(list);
//
//        setSize(new V3(197, 38));
//        setColor(color);
//
//        onFocused((element, isFocused) -> {
//            if (isFocused) {
//                expand();
//                SoundPlayer.play(Sound.RANDOM_CLICK, 1, 1.3f);
//            } else collapse();
//        });
//
//        onHover((element, isHover) -> {
//            if (isHover)
//                Animation.play(element, "interactive", 0.1, (e, progress) -> {
//                    element.getColor().set(baseColor.progressTo(hoverColor, progress));
//                });
//            else
//                Animation.play(element, "interactive", 0.1, (e, progress) -> {
//                    element.getColor().set(baseColor.progressTo(hoverColor, 1 - progress));
//                });
//        });
//    }
//
//    public String[] getElements() {
//        List<String> elements = new ArrayList<>();
//        for (AbstractElement element : scrollView.getChilds())
//            elements.add(((ru.cristalix.enginex.element.DropDownList.DropDownElement) element).getName());
//        return elements.toArray(new String[0]);
//    }
//
//    public void setElements(String... list) {
//        if (list.length < 1)
//            throw new IllegalArgumentException("The DropDownList must contain at least one element");
//
//        scrollView.clearChilds();
//        for (int i = 0; i < list.length; i++) {
//            String element = list[i];
//            scrollView.addChild(new ru.cristalix.enginex.element.DropDownList.DropDownElement(element, i));
//        }
//        rescaleScrollView();
//        setSelected((ru.cristalix.enginex.element.DropDownList.DropDownElement) scrollView.getChilds().get(0));
//    }
//
//    public void expand() {
//        if (isExpanded) return;
//        isExpanded = true;
//        setInteractive(false);
//        if (Enginex.getHoverController().getFocusedElement() != this) Enginex.getHoverController().setFocusedElement(this);
//
//        Animation.play(arrow, "rotate", 0.1, (element, progress) -> arrow.getRotation().setZ(180 - 180 * progress));
//        mask.setEnabled(true);
//        Animation.play(mask, "play", 0.1, (element, progress) -> {
//            double sizeY = 6 + scrollView.getSize().getY();
//            mask.getSize().setY(sizeY * progress);
//        });
//    }
//
//    public void collapse() {
//        if (!isExpanded) return;
//        isExpanded = false;
//        setInteractive(true);
//
//        Animation.play(arrow, "rotate", 0.1, (element, progress) -> arrow.getRotation().setZ(180 * progress));
//        Animation.play(mask, "play", 0.1, (element, progress) -> {
//            double sizeY = 6 + scrollView.getSize().getY();
//            mask.getSize().setY(sizeY - sizeY * progress);
//        }).onComplete(element -> element.setEnabled(false));
//    }
//
//    public ru.cristalix.enginex.element.DropDownList setSelected(ru.cristalix.enginex.element.DropDownList.DropDownElement element) {
//        if (element == selectedElement) return this;
//        selectedElement = element;
//        selectedElementText.setValue(element.getName());
//
//        if (onSelectListeners != null)
//            for (BiConsumer<ru.cristalix.enginex.element.DropDownList, ru.cristalix.enginex.element.DropDownList.DropDownElement> consumer : onSelectListeners) consumer.accept(this, element);
//
//        return this;
//    }
//
//    public void onSelect(BiConsumer<ru.cristalix.enginex.element.DropDownList, ru.cristalix.enginex.element.DropDownList.DropDownElement> consumer) {
//        if (onSelectListeners == null)
//            onSelectListeners = new ArrayList<>();
//        onSelectListeners.add(consumer);
//    }
//
//    @Override
//    public AbstractElement setColor(Color color) {
//        baseColor = color.clone();
//        hoverColor = Palette.getBrighterColor(color);
//        mask.setColor(color.clone());
//        maskOutlineHider.setColor(color.clone());
//        scrollView.getHandle().setColor(hoverColor.clone());
//        Color childColor = Palette.getBrighterColor(color);
//        for (AbstractElement child : scrollView.getChilds())
//            child.setColor(childColor.clone());
//        return super.setColor(color);
//    }
//
//    @Override
//    public AbstractElement setSize(V3 size) {
//        double sizeX = size.getX();
//        mask.getSize().setX(sizeX);
//        maskOutlineHider.getSize().setX(sizeX-4);
//        scrollView.setSize(scrollView.getSize().setX(sizeX));
//        for (AbstractElement child : scrollView.getChilds())
//            child.getSize().setX(sizeX-4);
//        rescaleScrollView();
//        return super.setSize(size);
//    }
//
//    private void rescaleScrollView() {
//        VerticalLayout layout = scrollView.getLayout();
//        double sizeY = Math.min(layout.getSize().getY(), 190);
//        scrollView.setSize(scrollView.getSize().setY(sizeY));
//        scrollView.getBar().getSize().setY(sizeY - 8);
//    }
//
//    @Override
//    public void parseFromJson(JsonObject json) {
//        if (json.has("elements")) {
//            JsonArray array = json.get("elements").getAsJsonArray();
//            List<String> list = new ArrayList<>();
//            for (JsonElement element : array)
//                list.add(element.getAsString());
//            setElements(list.toArray(new String[0]));
//        }
//        super.parseFromJson(json);
//    }
//
//    @Override
//    public ru.cristalix.enginex.element.DropDownList copy(AbstractElement element) {
//        super.copy(element);
//        ru.cristalix.enginex.element.DropDownList dropDownList = (ru.cristalix.enginex.element.DropDownList) element;
//        dropDownList.setElements(getElements());
//
//        return dropDownList;
//    }
//
//    @Override
//    public ru.cristalix.enginex.element.DropDownList clone() {
//        return copy(new ru.cristalix.enginex.element.DropDownList("...", "..."));
//    }
//
//    public class DropDownElement extends Button {
//        private final int index;
//
//        private DropDownElement(String name, int index) {
//            super(name);
//            this.index = index;
//            setOutline(0);
//            setOrigin(Relative.CENTER);
//            setSize(new V3(ru.cristalix.enginex.element.DropDownList.this.getSize().getX()-4, 38));
//            setColor(Palette.getBrighterColor(ru.cristalix.enginex.element.DropDownList.this.getColor()));
//            getText().setOriginAndAlign(Relative.LEFT)
//                    .setPos(new V3(12, 0));
//
//            onLeftClick((element) -> {
//                ru.cristalix.enginex.element.DropDownList.this.setSelected(this);
//            });
//        }
//
//        @Override
//        public AbstractElement setColor(Color color) {
//            hoverColor = color;
//            color = color.alpha(0);
//            defaultColor = color;
//            activeColor = color;
//            disableColor = color;
//            this.color = color;
//            return this;
//        }
//    }
}
