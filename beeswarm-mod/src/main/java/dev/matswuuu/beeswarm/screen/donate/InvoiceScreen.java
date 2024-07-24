package dev.matswuuu.beeswarm.screen.donate;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceScreen extends GuiScreen {
//
//    public static final int key = Keyboard.KEY_I;
//
//    CarvedRectangle container = new CarvedRectangle();
//
//    public InvoiceScreen(int balance, Collection<InvoiceGroup> elements) {
//        val sorted = new ArrayList<>(elements);
//        val comparator = Comparator.comparing(o -> ((InvoiceGroup) o).getPriority());
//        sorted.sort(comparator);
//
//        val layout = new VerticalLayout(20);
//        val scroll = new VerticalScrollView<VerticalLayout>()
//                .setSize(new V3(950, 800))
//                .setColor(Palette.GREY_DARK.alpha(0.62))
//                .setOriginAndAlign(Relative.CENTER)
//                .addChild(layout);
//
//        for (val e : sorted)
//            layout.addChild(e);
//
//        val label = new Text(balance + " \uE0FA")
//                .setPos(new V3(0, -30))
//                .setOriginAndAlign(Relative.TOP_RIGHT);
//
//        container.setColor(Palette.GREY_DARK.alpha(0))
//                .setSize(new V3(950, 800))
//                .setOriginAndAlign(Relative.CENTER)
//                .addChild(label, scroll);
//
//        addChild(container);
//    }
//
//    @Override
//    public void keyTyped(Screen screen, char c, int code) {
//        if ((code == 1) || (code == key)) {
//            close();
//        } else {
//            val focusedElement = Enginex.getHoverController().getFocusedElement();
//            if (focusedElement != null) focusedElement.keyPress(code);
//        }
//    }
//
//    @Override
//    public void open() {
//        super.open();
//
//        Animation.play(container, "show", 0.2, (e, progress) -> {
//            val scale = 0.75 + 0.25 * progress;
//
//            e.setAlpha(progress).getScale().set(scale);
//        });
//    }
//
//    @Override
//    public void close() {
//        val clip = Animation.play(container, "close", 0.15, (e, progress) -> {
//            val alpha = 1 - progress;
//            val scale = 1 - 0.3 * progress;
//
//            e.setAlpha(alpha).getScale().set(scale);
//        });
//
//        clip.onComplete(element -> super.close());
//    }

}
