package com.napolejavaon.boost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Scrollable in-game handbook viewer. Author: NapoleonJavaON
 */
public class HandbookScreen extends Screen {

    private final Screen parent;
    private final List<Handbook.Section> sections = Handbook.sections();
    private int scroll = 0;
    private int contentHeight = 0;

    public HandbookScreen(Screen parent) {
        super(Text.literal("Rustcraft Boost — Справочник (by NapoleonJavaON)"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b ->
                this.client.setScreen(parent)).dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) (vertical * 24));
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 16, 0x3DDC84);

        int x = this.width / 2 - 140;
        int y = 36 - scroll;
        int maxWidth = 280;
        contentHeight = 0;

        // clip via scissor for clean scrolling
        ctx.enableScissor(0, 36, this.width, this.height - 32);
        for (Handbook.Section s : sections) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(s.title()), x, y, 0x3DDC84);
            y += 14;
            for (String line : wrap(s.body(), maxWidth)) {
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(line), x, y, 0xE6F2EA);
                y += 11;
            }
            y += 8;
        }
        contentHeight = y + scroll;
        ctx.disableScissor();

        // scrollbar
        int viewH = this.height - 68;
        if (contentHeight > viewH) {
            int barH = Math.max(20, viewH * viewH / contentHeight);
            int barY = 36 + (viewH - barH) * scroll / (contentHeight - viewH);
            ctx.fill(this.width - 10, barY, this.width - 6, barY + barH, 0xFF3DDC84);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private java.util.List<String> wrap(String text, int maxWidthPx) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String para : text.split("\n")) {
            if (para.isEmpty()) { out.add(""); continue; }
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = cur.length() == 0 ? word : cur + " " + word;
                if (this.textRenderer.getWidth(test) > maxWidthPx && cur.length() > 0) {
                    out.add(cur.toString());
                    cur = new StringBuilder(word);
                } else {
                    cur = new StringBuilder(test);
                }
            }
            if (cur.length() > 0) out.add(cur.toString());
        }
        return out;
    }

    @Override
    public boolean shouldPause() { return false; }
}