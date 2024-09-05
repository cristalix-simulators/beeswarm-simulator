package dev.matswuuu.beeswarm.element;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.element.InputTextValidateEvent;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.FontRenderer;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.event.FocusedEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.event.input.KeyPressEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Input extends AbstractCarvedRectangle<Input> {

    public static final String NUMBERS_FILTER = "0123456789";
    public static final String CHARACTERS_FILTER;
    public static final String ADVANCED_FILTER;
    private static final Color SELECTION_COLOR = new Color(0, 0, 1d, 1d);

    static {
        var alphabet = "abcdefghijklmnopqrstuvwxyzабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        alphabet += alphabet.toUpperCase();
        CHARACTERS_FILTER = alphabet;
        ADVANCED_FILTER = alphabet + "0123456789-_. ";
    }

    @Getter
    String text = "";
    String placeholder = "";
    int cursorPos;
    int selectionPos;
    @Getter
    int[] filter;
    @Getter
    int limit;
    boolean isRepeatingEnableBefore;
    long lastCursorSetTime;
    long lastPasteTime;

    @Getter
    int normalTextColor = Palette.WHITE.getDecimal();
    @Getter
    int focusedTextColor = Palette.GREY_LIGHT.getDecimal();
    @Getter
    @Setter
    @Accessors(chain = true)
    Color selectOutlineColor = Palette.BLUE;

    public Input() {
        setSize(new V3(128, 38));
        setColor(Palette.GREY.alpha(0.28));

        registerEvent(KeyPressEvent.class, event -> {
            val code = event.getKey();
            if (code == Keyboard.KEY_BACK) {
                deleteCharacter();
            } else if (code == Keyboard.KEY_RETURN) {
                Enginex.getHoverController().setFocusedElement(null);
            } else if (code == Keyboard.KEY_C && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                val copyText = getSelectedText();
                if (copyText.isEmpty()) return;
                Enginex.getClientApi().clipboard().setContent(copyText);
            } else if (code == Keyboard.KEY_X && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                val copyText = getSelectedText();
                if (copyText.isEmpty()) return;
                Enginex.getClientApi().clipboard().setContent(copyText);
                deleteCharacter();
            } else if (code == Keyboard.KEY_A && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                selectionPos = 0;
                setCursorPos(text.length());
            } else if (code == Keyboard.KEY_LEFT) {
                moveCursor(-1, true);
            } else if (code == Keyboard.KEY_RIGHT) {
                moveCursor(1, true);
            } else {
                typeCharacter(Keyboard.getEventCharacter());
            }
        });
        registerEvent(FocusedEvent.class, event -> {
            setOutlineColor(isFocused ? selectOutlineColor : null);
            setCursorPos(isFocused ? text.length() : 0);
            selectionPos = cursorPos;

            if (event.isFocused()) {
                isRepeatingEnableBefore = Keyboard.areRepeatEventsEnabled();
                Keyboard.enableRepeatEvents(true);
            } else
                Keyboard.enableRepeatEvents(isRepeatingEnableBefore);
        });
    }

    public static boolean isAllowedCharacter(char character) {
        return character != 167 && character >= 32 && character != 127;
    }

    public Input setTextSilently(String text) {
        val event = new InputTextValidateEvent(this, text);
        fireEvent(event);

        this.text = event.getValidatedText();
        setCursorPos(this.text.isEmpty() ? 0 : this.text.length() - 1);

        return this;
    }

    public Input setText(String text) {
        setTextSilently(text);
        fireEvent(new InputTextUpdateEvent(this, this.text));
        return this;
    }

    public Input setPlaceHolder(String placeHolder) {
        this.placeholder = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(placeHolder);
        return this;
    }

    public Input setFilter(String filter) {
        return setFilter(filter.chars().toArray());
    }

    public Input setFilter(int... filter) {
        this.filter = filter;
        return this;
    }

    public Input setLimit(int limit) {
        this.limit = limit;
        return this;
    }

    public Input setNormalTextColor(Color color) {
        this.normalTextColor = color.getDecimal();
        return this;
    }

    public Input setFocusedTextColor(Color color) {
        this.focusedTextColor = color.getDecimal();
        return this;
    }

    public void deleteCharacter() {
        if (text.isEmpty()) return;
        val hasSelection = hasSelection();
        val repeatDelete = !hasSelection && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && !text.endsWith(" ");

        val pos1 = hasSelection ? Math.min(cursorPos, selectionPos) : Math.max(cursorPos - 1, 0);
        val pos2 = hasSelection ? Math.max(cursorPos, selectionPos) : cursorPos;

        val s1 = text.substring(0, pos1);
        val s2 = text.substring(pos2);

        setText(s1 + s2);
        setCursorPos(pos1);
        selectionPos = pos1;
        if (repeatDelete) deleteCharacter();
    }

    public void typeText(String text) {
        for (char character : text.toCharArray())
            typeCharacter(character);
    }

    public void typeCharacter(char character) {
        if (!isAllowedCharacter(character)) return;
        if (hasSelection()) deleteCharacter();
        if (limit != 0 && text.length() >= limit) return;
        if (filter != null && Arrays.stream(filter).noneMatch(i -> i == character)) return;

        if (cursorPos == text.length())
            setText(text += character);
        else {
            val s1 = text.substring(0, cursorPos);
            val s2 = text.substring(cursorPos);
            setText(s1 + character + s2);
        }

        moveCursor(1, false);
    }

    @Override
    public void pasteText(String text) {
        val currentTime = System.currentTimeMillis();
        if (currentTime - lastPasteTime > 250) {
            lastPasteTime = currentTime;
            typeText(text);
        }
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);

        val fontRenderer = Enginex.getClientApi().fontRenderer();
        val absoluteScale = getAbsoluteScale();
        val holderSize = new V3(size.getX() - 22, 18).multiply(absoluteScale);

        val cursorX = text.isEmpty() ? 0 : fontRenderer.getStringWidth(text.substring(0, cursorPos));
        val textOffset = cursorX * 2 > size.getX() - 36 ? (float) (size.getX() - 36 - cursorX * 2) / 2 : 0;

        GlStateManager.pushMatrix();
        GlStateManager.translate(11, 11, 0);
        GLUtils.enableScissor(new V3(0, -3), holderSize);
        GlStateManager.scale(2, 2, 2);

        if (isFocused() || !text.isEmpty())
            fontRenderer.drawString(text, textOffset, 0, normalTextColor, false);
        else
            fontRenderer.drawString(placeholder, textOffset, 0, focusedTextColor, false);

        if (cursorPos - selectionPos != 0) {
            val pos1 = Math.min(cursorPos, selectionPos);
            val pos2 = Math.max(cursorPos, selectionPos);
            val minX = textOffset + fontRenderer.getStringWidth(text.substring(0, pos1));
            val maxX = textOffset + fontRenderer.getStringWidth(text.substring(0, pos2));

            GlStateManager.enableColorLogic();
            GlStateManager.colorLogicOp(GL11.GL_OR_REVERSE);
            SELECTION_COLOR.apply();
            SimpleDrawer.drawRect(minX, -2, maxX, 16);
            GlStateManager.disableColorLogic();
        }

        if (isFocused() && (Instant.now().toEpochMilli() - lastCursorSetTime) % 600 < 300) {
            if (cursorPos == text.length())
                fontRenderer.drawString("_", cursorX + textOffset, 0, normalTextColor, false);
            else {
                val x = cursorX + textOffset;
                Palette.WHITE.apply();
                SimpleDrawer.drawRect(x, -2, x + 1, 16);
            }
        }

        GLUtils.disableScissor();
        GlStateManager.popMatrix();
    }

    protected void setCursorPos(int cursorPos) {
        this.cursorPos = cursorPos;
        lastCursorSetTime = System.currentTimeMillis();
    }

    protected void moveCursor(int move, boolean select) {
        val makeSelect = select && Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
        var newCursorPos = Math.min(Math.max(cursorPos + move, 0), text.length());

        if (!makeSelect && hasSelection()) {
            if (move < 0)
                newCursorPos = Math.min(cursorPos, selectionPos);
            else
                newCursorPos = Math.max(cursorPos, selectionPos);
        }

        if (!makeSelect) selectionPos = newCursorPos;
        setCursorPos(newCursorPos);
    }

    protected boolean hasSelection() {
        return cursorPos - selectionPos != 0;
    }

    protected String getSelectedText() {
        if (text.isEmpty() || !hasSelection()) return "";
        val pos1 = Math.min(cursorPos, selectionPos);
        val pos2 = Math.max(cursorPos, selectionPos);
        return text.substring(pos1, pos2);
    }

    @Override
    public void parseFromJson(JsonObject json) {
        if (json.has("placeholder")) setPlaceHolder(json.get("placeholder").getAsString());
        if (json.has("filter")) setFilter(json.get("filter").getAsString());
        if (json.has("limit")) setLimit(json.get("limit").getAsInt());
        super.parseFromJson(json);
    }

    @Override
    public Input copy(Input element) {
        super.copy(element);
        element.setPlaceHolder(placeholder)
                .setFilter(filter)
                .setLimit(limit);
        return element;
    }

    @Override
    public Input clone() {
        return copy(new Input());
    }
    
}
