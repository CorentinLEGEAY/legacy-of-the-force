package com.legacyoftheforce.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

/** Local reading surface: scrolling never sends a menu action or moves an item. */
final class ReadOnlyTextPane extends AbstractWidget {
    private static final int LINE_HEIGHT = 10;
    private record Row(FormattedCharSequence text, String spoken) {}
    private final List<Row> rows = new ArrayList<>();
    private List<Component> paragraphs = List.of();
    private int offset;

    ReadOnlyTextPane(int x, int y, int width, int height, Component title) {
        super(x, y, width, height, title);
    }

    void setParagraphs(List<Component> value) {
        if (paragraphs.equals(value)) return;
        paragraphs = value.stream().map(text -> (Component) text.copy()).toList();
        rows.clear();
        var font = Minecraft.getInstance().font;
        for (var paragraph : paragraphs) {
            var wrapped = font.split(paragraph, Math.max(1, width - 12));
            if (wrapped.isEmpty()) rows.add(new Row(FormattedCharSequence.EMPTY, ""));
            for (var sequence : wrapped) {
                var spoken = new StringBuilder();
                sequence.accept((index, style, character) -> { spoken.appendCodePoint(character); return true; });
                rows.add(new Row(sequence, spoken.toString()));
            }
        }
        setOffset(offset);
    }

    int offset() { return offset; }
    private int capacity() { return Math.max(1, height / LINE_HEIGHT); }
    private int maximumOffset() { return Math.max(0, rows.size() - capacity()); }
    void setOffset(int value) { offset = Math.clamp(value, 0, maximumOffset()); }
    void pageBy(int direction) { setOffset(offset + direction * Math.max(1, capacity() - 1)); }

    static Button.Builder pageButton(boolean next, Runnable action) {
        var name = Component.translatable("reading.legacyoftheforce." + (next ? "next" : "previous"));
        return Button.builder(Component.literal(next ? "▼" : "▲"), button -> action.run())
                .tooltip(Tooltip.create(name))
                .createNarration(ignored -> AbstractWidget.wrapDefaultNarrationMessage(name));
    }

    @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        graphics.enableScissor(getX(), getY(), getX()+width, getY()+height);
        for (int line = 0; line < capacity() && offset+line < rows.size(); line++) {
            graphics.drawString(font, rows.get(offset+line).text(), getX()+2,
                    getY()+line*LINE_HEIGHT, 0xd5e9e9, false);
        }
        if (maximumOffset() > 0) {
            int track = Math.max(1, height-4);
            int thumb = Math.min(track, Math.max(6, track*capacity()/rows.size()));
            int top = getY()+2+(track-thumb)*offset/maximumOffset();
            graphics.fill(getX()+width-3, getY()+2, getX()+width-1, getY()+height-2, 0xff334858);
            graphics.fill(getX()+width-3, top, getX()+width-1, top+thumb, 0xffc9f5ff);
        }
        graphics.disableScissor();
        if (isFocused()) graphics.renderOutline(getX()-1, getY()-1, width+2, height+2, 0xffc9f5ff);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 0 || !active || !visible || !isMouseOver(x, y)) return false;
        setFocused(true);
        return true;
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!active || !visible || !isMouseOver(x, y) || vertical == 0) return false;
        int lines = (int) Math.min(12, Math.max(1, Math.ceil(Math.abs(vertical)*3)));
        setOffset(offset + (vertical > 0 ? -lines : lines));
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (!isFocused() || !active || !visible) return false;
        switch (key) {
            case GLFW.GLFW_KEY_UP -> setOffset(offset-1);
            case GLFW.GLFW_KEY_DOWN -> setOffset(offset+1);
            case GLFW.GLFW_KEY_PAGE_UP -> pageBy(-1);
            case GLFW.GLFW_KEY_PAGE_DOWN -> pageBy(1);
            case GLFW.GLFW_KEY_HOME -> setOffset(0);
            case GLFW.GLFW_KEY_END -> setOffset(maximumOffset());
            default -> { return super.keyPressed(key, scan, modifiers); }
        }
        return true;
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
        output.add(NarratedElementType.USAGE, Component.translatable("reading.legacyoftheforce.controls"));
        if (rows.isEmpty()) return;
        output.add(NarratedElementType.POSITION, Component.translatable("reading.legacyoftheforce.position",
                offset+1, Math.min(rows.size(), offset+capacity()), rows.size()));
        var spoken = new StringBuilder();
        for (int line = offset; line < Math.min(rows.size(), offset+capacity()); line++) {
            spoken.append(rows.get(line).spoken()).append('\n');
        }
        output.add(NarratedElementType.HINT, spoken.toString());
    }
}
