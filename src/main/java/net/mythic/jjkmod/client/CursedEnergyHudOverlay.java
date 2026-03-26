package net.mythic.jjkmod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class CursedEnergyHudOverlay {

    // Compact bar dimensions
    private static final int BAR_WIDTH = 62;
    private static final int BAR_HEIGHT = 5;
    private static final int MARGIN = 6;

    // Minecraft-style 3D bevel colors (purple theme for cursed energy)
    private static final int BORDER_OUTER = 0xFF000000;
    private static final int BORDER_TOP_LEFT = 0xFF55004D;
    private static final int BORDER_BOT_RIGHT = 0xFF1A0018;
    private static final int BAR_BG = 0xFF2D0029;
    private static final int BAR_FILL = 0xFF9B30FF;
    private static final int BAR_FILL_HIGHLIGHT = 0xFFB76BFF;
    private static final int TEXT_COLOR = 0xFFD4A0FF;

    public static void render(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        int current = ClientCursedEnergyData.getCurrentEnergy();
        int max = ClientCursedEnergyData.getMaxEnergy();

        if (max <= 0) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        String valueText = current + "/" + max;
        int textWidth = textRenderer.getWidth(valueText);

        // Bar area width including 2px border on each side
        int barAreaWidth = BAR_WIDTH + 4;
        int widgetWidth = Math.max(barAreaWidth, textWidth);

        // Position in bottom-right, above the hotbar
        int baseX = screenWidth - widgetWidth - MARGIN;
        int baseY = screenHeight - 32;

        // Draw value text centered above the bar with Minecraft-style drop shadow
        int textX = baseX + (widgetWidth - textWidth) / 2;
        drawContext.drawText(textRenderer, valueText, textX, baseY, TEXT_COLOR, true);

        // Bar positioned below the text
        int barX = baseX + (widgetWidth - barAreaWidth) / 2;
        int barY = baseY + 12;

        // Minecraft-style 3D beveled border
        // Outer black border
        drawContext.fill(barX, barY, barX + barAreaWidth, barY + BAR_HEIGHT + 4, BORDER_OUTER);
        // Top-left highlight edge
        drawContext.fill(barX + 1, barY + 1, barX + barAreaWidth - 1, barY + BAR_HEIGHT + 3, BORDER_TOP_LEFT);
        // Bottom-right shadow edge (overwrites part of highlight to create bevel)
        drawContext.fill(barX + 2, barY + 2, barX + barAreaWidth - 1, barY + BAR_HEIGHT + 3, BORDER_BOT_RIGHT);
        // Inner bar background
        drawContext.fill(barX + 2, barY + 2, barX + barAreaWidth - 2, barY + BAR_HEIGHT + 2, BAR_BG);

        // Filled portion of the bar
        float ratio = Math.min((float) current / max, 1.0f);
        int filledWidth = (int) (BAR_WIDTH * ratio);
        if (filledWidth > 0) {
            // Main fill
            drawContext.fill(barX + 2, barY + 2, barX + 2 + filledWidth, barY + BAR_HEIGHT + 2, BAR_FILL);
            // 1px highlight on top of fill for depth
            drawContext.fill(barX + 2, barY + 2, barX + 2 + filledWidth, barY + 3, BAR_FILL_HIGHLIGHT);
        }
    }
}
