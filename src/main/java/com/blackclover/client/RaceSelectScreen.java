package com.blackclover.client;

import com.blackclover.network.ChooseRacePacket;
import com.blackclover.network.ModNetwork;
import com.blackclover.race.Race;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class RaceSelectScreen extends Screen {
    private static final int BUTTON_W = 110;

    public RaceSelectScreen() {
        super(Component.translatable("screen.blackclover.race.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        addRenderableWidget(Button.builder(Component.translatable(Race.DARK_ELF.translationKey()),
                b -> choose(Race.DARK_ELF)).bounds(cx - BUTTON_W - 5, cy - 10, BUTTON_W, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(Race.HUMAN.translationKey()),
                b -> choose(Race.HUMAN)).bounds(cx + 5, cy - 10, BUTTON_W, 20).build());
    }

    private void choose(Race race) {
        ModNetwork.CHANNEL.sendToServer(new ChooseRacePacket(race.id));
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int cx = this.width / 2;
        int cy = this.height / 2;
        g.drawCenteredString(this.font, this.title, cx, cy - 50, 0xFFFFFF);
        drawDescription(g, Race.DARK_ELF, cx - BUTTON_W / 2 - 5, cy + 18);
        drawDescription(g, Race.HUMAN, cx + BUTTON_W / 2 + 5, cy + 18);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawDescription(GuiGraphics g, Race race, int centerX, int y) {
        List<FormattedCharSequence> lines = this.font.split(
                Component.translatable(race.translationKey() + ".desc"), BUTTON_W + 10);
        for (FormattedCharSequence line : lines) {
            g.drawString(this.font, line, centerX - this.font.width(line) / 2, y, 0xAAAAAA);
            y += 10;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
