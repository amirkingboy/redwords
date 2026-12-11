package ir.redwords;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class WordScreen extends Screen {
    private TextFieldWidget input;
    private int page = 0;

    public WordScreen() { super(Text.literal("Red Words")); }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        input = new TextFieldWidget(textRenderer, left, 30, 240, 20, Text.literal("word"));
        input.setMaxLength(64);
        addDrawableChild(input);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add"), b -> addWord())
                .dimensions(left + 248, 30, 60, 20).build());

        int perPage = Math.max(2, (height - 120) / 22) * 2;
        int pages = Math.max(1, (WordList.WORDS.size() + perPage - 1) / perPage);
        page = Math.max(0, Math.min(page, pages - 1));
        for (int i = 0; i < perPage && page * perPage + i < WordList.WORDS.size(); i++) {
            String word = WordList.WORDS.get(page * perPage + i);
            addDrawableChild(ButtonWidget.builder(Text.literal(word + "   [x]"), b -> {
                WordList.remove(word);
                clearAndInit();
            }).dimensions(left + (i % 2) * 156, 60 + (i / 2) * 22, 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { page--; clearAndInit(); })
                .dimensions(left, height - 30, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { page++; clearAndInit(); })
                .dimensions(left + 268, height - 30, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 50, height - 30, 100, 20).build());
        setInitialFocus(input);
    }

    private void addWord() {
        WordList.add(input.getText());
        page = 0;
        clearAndInit();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            addWord();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFF5555);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
