package dev.matswuuu.beeswarm.tutorial;

import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TutorialSequence {

    String id;
    List<TutorialHintElement> hints;

    @NonFinal
    int currentIndex = -1;
    @NonFinal
    long nextClick;

    public TutorialSequence(String id, List<TutorialHintElement> hints) {
        this.id = id;
        this.hints = hints;
        update();
    }

    public TutorialSequence(String id, TutorialHintElement... hints) {
        this(id, new ArrayList<>(Arrays.asList(hints)));
    }

    private void update() {
        for (val hint : hints) {
            hint.setSequence(this);
            hint.setActive(false);
        }
    }

    public void addHint(int index, TutorialHintElement hint) {
        hints.add(index, hint);
        update();
    }

    public void addHint(TutorialHintElement... hints) {
        this.hints.addAll(Arrays.asList(hints));
        update();
    }

    public TutorialHintElement getCurrent() {
        return currentIndex >= 0 ? hints.get(currentIndex) : null;
    }

    public void next(int index) {
        // Prevent from instant click
        val current = System.currentTimeMillis();
        if (nextClick > current) return;
        nextClick = current + 100;

        currentIndex = index;
        update();
        if (currentIndex + 1 >= hints.size()) {
            TutorialService.get().addRead(id);
            return;
        }

        currentIndex++;
        val next = hints.get(currentIndex);
        next.setActive(true);
        next.playAppearAnimation();
    }

    public void next() {
        next(currentIndex);
    }

}
