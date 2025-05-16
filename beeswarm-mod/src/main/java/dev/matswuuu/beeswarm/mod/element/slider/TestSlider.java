package dev.matswuuu.beeswarm.mod.element.slider;

import lombok.Getter;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.selector.Slider;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;

/**
 * Slider представляет собой графический элемент, который позволяет пользователю выбирать значение
 * в пределах заданного диапазона, либо непрерывно, либо по шагам.
 */
public class TestSlider extends AbstractElement<TestSlider> {

    private final double stepsCount;
    private final double stepValue;

    @Getter
    protected final Mask line;
    @Getter
    protected final CarvedRectangle handle;
    @Getter
    protected final Image handleImage;

    @Getter
    protected SliderColor sliderColor = SliderColor.BLUE;
    @Getter
    protected boolean active = true;

    @Getter
    private double value;

    @Getter
    private boolean stepMode = false;
    @Getter
    private boolean moveMode = true;
    @Getter
    private boolean handleBounded = false;

    /**
     * Конструктор по умолчанию, инициализирующий слайдер с 5 шагами и пошаговым режимом.
     */
    public TestSlider() {
        this(5, true);
    }

    /**
     * Конструктор для создания слайдера с указанным количеством шагов и режимом.
     *
     * @param step       количество шагов
     * @param isStepMode включение пошагового режима
     */
    public TestSlider(int step, boolean isStepMode) {
        setInteractive(true);

        this.stepsCount = Math.max(step, 1);
        this.stepValue = 1.0 / this.stepsCount;
        this.stepMode = isStepMode;

        this.line = new Mask()
                .setSize(new V3(344, 16))
                .setCarveSize(2)
                .setOriginAndAlign(Relative.CENTER);
        addChild(line);

        this.handle = new CarvedRectangle()
                .setInteractive(true)
                .setSize(new V3(26, 26))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.LEFT);

        this.handleImage = new Image("enginex:textures/element/toggle/status/on")
                .setOriginAndAlign(Relative.CENTER)
                .setSize(new V3(14, 14));

        this.handle.addChild(handleImage);
        addChild(handle);

        setSize(new V3(344, 26));

        if (isStepMode) {
            for (int i = 0; i <= stepsCount; i++) {
                Rectangle rectangle = new Rectangle()
                        .setSize(new V3(4, this.size.getY()))
                        .setOriginAndAlign(new V3(i * stepValue, 0.5));
                line.addChild(rectangle);
            }
        }

        updateColor();
    }

    /**
     * Устанавливает цвета для ползунка, линии и шагов.
     *
     * @param handleColor цвет ползунка
     * @param lineColor   цвет линии
     * @param stepColor   цвет шагов
     * @return текущий экземпляр слайдера
     * @deprecated use {@link #setSliderColor(SliderColor)}
     */
    @Deprecated
    public TestSlider setColor(Color handleColor, Color lineColor, Color stepColor) {
        setSliderColor(new SliderColor(handleColor, lineColor, stepColor, handleColor, lineColor, stepColor));
        return this;
    }

    /**
     * Устанавливает новый цвет слайдера
     *
     * @param sliderColor цвет
     * @return текущий экземпляр слайдера
     */
    public TestSlider setSliderColor(SliderColor sliderColor) {
        this.sliderColor = sliderColor;
        updateColor();
        return this;
    }

    public void updateColor() {
        handle.setColor(active ? sliderColor.getHandleColor() : sliderColor.getHandleDisableColor());
        line.setColor(active ? sliderColor.getLineColor() : sliderColor.getLineDisableColor());
        Color stepColor = active ? sliderColor.getStepColor() : sliderColor.getStepDisableColor();
        for (AbstractElement<?> child : line.getChildren()) {
            child.setColor(stepColor);
        }
    }

    /**
     * Устанавливает размер слайдера.
     *
     * @param size размер слайдера
     * @return текущий экземпляр слайдера
     */
    public TestSlider setSize(V3 size) {
        super.setSize(size);

        double sizeY = size.getY();

        double lineHeight = sizeY - 10;
        line.setSize(new V3(size.getX(), lineHeight));

        handle.setSize(new V3(sizeY, sizeY));

        double imageSize = sizeY - 12;
        handleImage.setSize(new V3(imageSize, imageSize));

        updateHandle();
        return this;
    }

    /**
     * Устанавливает значение шага слайдера.
     *
     * @param step значение шага
     * @return текущий экземпляр слайдера
     */
    public TestSlider setStep(double step) {
        double finalStep = stepMode ? Math.round(step) : step;
        finalStep = Math.max(0, Math.min(finalStep, stepsCount));

        this.value = stepMode ? stepValue * finalStep : finalStep / stepsCount;

        updateHandle();
        fireEvent(new SliderUpdateEvent(this, getCurrentProgress()));

        return this;
    }

    /**
     * Устанавливает режим пошагового управления.
     *
     * @param isStepModeEnabled включение пошагового режима
     * @return текущий экземпляр слайдера
     */
    public TestSlider setStepMode(boolean isStepModeEnabled) {
        this.stepMode = isStepModeEnabled;
        if (!isStepModeEnabled) {
            line.clearChildren();
        } else {
            for (int i = 0; i <= stepsCount; i++) {
                Rectangle rectangle = new Rectangle()
                        .setSize(new V3(4, this.size.getY()))
                        .setOriginAndAlign(new V3(i * stepValue, 0.5));
                line.addChild(rectangle);
            }
            updateColor();
        }

        return this;
    }

    /**
     * Устанавливает режим перетаскивания ползунка.
     *
     * @param moveMode включение режима перетаскивания
     * @return текущий экземпляр слайдера
     */
    public TestSlider setMoveMode(boolean moveMode) {
        this.moveMode = moveMode;
        return this;
    }

    /**
     * Устанавливает, должно ли положение ползунка быть ограничено внутри границ слайдера.
     * Если {@code bounded} равно {@code true}, ползунок будет ограничен так, чтобы его центр
     * оставался внутри слайдера, и он не выходил за его пределы, учитывая его размер.
     * Если {@code bounded} равно {@code false}, ползунок может двигаться по всему диапазону.
     *
     * @return текущий экземпляр слайдера
     */
    public TestSlider setHandleBounded(boolean bounded) {
        this.handleBounded = bounded;
        updateHandle();
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        if (moveMode) {
            // В режиме moveMode обновляем значение только при нажатии на handle
            if (handle.isLeftPressed()) {
                updateSliderValue(mouseX);
            }
        } else {
            // При отключенном moveMode обновляем значение при нажатии на handle или на сам слайдер
            if (handle.isLeftPressed() || isLeftPressed) {
                updateSliderValue(mouseX);
            }
        }
    }

    /**
     * Обновляет положение ползунка. Если параметр {@code handleBounded} активен,
     * положение ползунка ограничивается так, чтобы его центр оставался внутри слайдера,
     * и он не выходил за его пределы, учитывая размер ползунка.
     * В противном случае, ползунок может двигаться по всему диапазону от 0 до 1.
     */
    private void updateHandle() {
        if (handleBounded) {
            double handleWidth = handle.getSize().getX();

            double clampedValue = Math.max(0.5 * handleWidth / size.getX(),
                    Math.min(value, 1 - 0.5 * handleWidth / size.getX()));

            handle.setAlign(new V3(clampedValue, 0.5));
        } else {
            handle.setAlign(new V3(value, 0.5));
        }
    }

    /**
     * Возвращает текущее значение прогресса слайдера.
     *
     * @return текущее значение прогресса
     */
    public double getCurrentProgress() {
        if (stepMode) {
            return Math.round(value / stepValue);
        } else {
            return value * stepsCount;
        }
    }

    /**
     * Обновляет значение слайдера на основе положения мыши.
     *
     * @param mouseX координата X мыши
     */
    private void updateSliderValue(double mouseX) {
        if (!active) return;

        double relativeX = mouseX - bakedMatrix[12];
        double newValue = relativeX / (size.getX() * getAbsoluteScale().getX());

        if (stepMode) {
            double step = Math.round(newValue / stepValue);
            newValue = stepValue * step;
        }

        newValue = Math.min(Math.max(newValue, 0), 1);

        if (value != newValue) {
            value = newValue;
            double step = getCurrentProgress();
            fireEvent(new SliderUpdateEvent(this, step));
            updateHandle();
        }
    }

    /**
     * Устанавливает значение слайдера и обновляет позицию ползунка.
     * Значение должно быть в радиусе от 0 до 1.
     *
     * @param value новое значение
     * @return текущий экземпляр слайдера
     * @throws IllegalArgumentException если значение меньше 0 или больше 1
     */
    public TestSlider setValue(double value) {
        if (value < 0 || value > 1) {
            throw new IllegalArgumentException("Value should be between 0 and 1");
        }
        this.value = value;
        updateHandle();
        return this;
    }

    public TestSlider setActive(boolean isActive) {
        if (this.active == isActive) return this;
        this.active = isActive;
        updateColor();
        return this;
    }

    /**
     * Создает копию текущего слайдера.
     *
     * @return новая копия слайдера
     */
    @Override
    public TestSlider clone() {
        TestSlider slider = super.clone();
        return copy(slider);
    }

}
