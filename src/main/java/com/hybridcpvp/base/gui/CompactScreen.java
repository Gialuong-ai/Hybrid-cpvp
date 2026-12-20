package com.hybridcpvp.base.gui;

import com.hybridcpvp.base.core.ConfigManager;
import com.hybridcpvp.base.core.Module;
import com.hybridcpvp.base.core.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Deliberately minimal: one column of on/off buttons, one per registered
 * module. A starting point for a real HUD/menu, not a finished one.
 *
 * <p>Only ever opened in standalone mode (see {@code HybridMod}'s keybind
 * handler). Under Meteor Client, Meteor's own module list/bind UI is used
 * instead and this screen is never referenced.</p>
 */
public class CompactScreen extends Screen {

    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    private static final int LIST_START_Y = 40;

    public CompactScreen() {
        super(Text.literal("Hybrid CPvP Base"));
    }

    @Override
    protected void init() {
        int x = (this.width - BUTTON_WIDTH) / 2;
        int y = LIST_START_Y;

        for (Module module : ModuleManager.get().getAll()) {
            this.addDrawableChild(
                    ButtonWidget.builder(buttonLabel(module), button -> {
                                module.toggle();
                                button.setMessage(buttonLabel(module));
                                ConfigManager.get().save();
                            })
                            .dimensions(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                            .build()
            );

            y += BUTTON_HEIGHT + BUTTON_GAP;
        }
    }

    private static Text buttonLabel(Module module) {
        String state = module.isEnabled() ? "ON" : "OFF";
        return Text.literal(module.getName() + ": " + state);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
