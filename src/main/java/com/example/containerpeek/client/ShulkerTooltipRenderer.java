package com.example.containerpeek.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.ArrayList;

/**
 * Renders a visual grid preview of a shulker box's contents as a tooltip overlay.
 * Shows a 9x3 grid mimicking the shulker box inventory layout.
 */
public class ShulkerTooltipRenderer {

    // Grid dimensions
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;
    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 6;
    private static final int HEADER_HEIGHT = 14;

    /**
     * Renders a shulker box contents preview at the given screen position.
     * Called from the HandledScreenMixin when hovering over a shulker box item.
     */
    public static void renderShulkerPreview(DrawContext context, ItemStack shulkerStack, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        // Get the container contents from the shulker box item
        ContainerComponent container = shulkerStack.get(DataComponentTypes.CONTAINER);
        if (container == null) return;

        // Collect items into a list (max 27 slots)
        List<ItemStack> items = new ArrayList<>();
        container.stream().forEach(items::add);

        // Calculate panel dimensions
        int gridWidth = COLUMNS * SLOT_SIZE;
        int gridHeight = ROWS * SLOT_SIZE;
        int panelWidth = gridWidth + PADDING * 2;
        int panelHeight = gridHeight + PADDING * 2 + HEADER_HEIGHT;

        // Always position the panel to the LEFT of the cursor
        int screenHeight = client.getWindow().getScaledHeight();
        int x = mouseX - panelWidth - 12;
        int y = mouseY - panelHeight - 4;

        // Keep on screen
        if (x < 4) {
            x = 4;
        }
        if (y < 4) {
            y = mouseY + 16;
        }
        if (y + panelHeight > screenHeight) {
            y = screenHeight - panelHeight - 4;
        }

        // Draw background panel (dark, semi-transparent)
        int bgColor = 0xE0100820; // Dark purple-ish, high alpha
        int borderColor = 0xFF5000A0; // Purple border
        int borderHighlight = 0xFF8040D0; // Lighter purple

        // Outer border
        context.fill(x - 1, y - 1, x + panelWidth + 1, y + panelHeight + 1, borderColor);
        // Inner background
        context.fill(x, y, x + panelWidth, y + panelHeight, bgColor);
        // Top highlight line
        context.fill(x, y, x + panelWidth, y + 1, borderHighlight);
        // Left highlight line
        context.fill(x, y, x + 1, y + panelHeight, borderHighlight);

        // Draw header text (item name)
        TextRenderer textRenderer = client.textRenderer;
        Text name = shulkerStack.getName();
        context.drawText(textRenderer, name, x + PADDING, y + 3, 0xFFE0B0FF, true);

        // Draw slot grid
        int gridStartX = x + PADDING;
        int gridStartY = y + HEADER_HEIGHT + PADDING - 2;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int slotX = gridStartX + col * SLOT_SIZE;
                int slotY = gridStartY + row * SLOT_SIZE;
                int index = row * COLUMNS + col;

                // Draw slot background
                context.fill(slotX, slotY, slotX + SLOT_SIZE - 1, slotY + SLOT_SIZE - 1, 0x80201040);

                // Draw item if present
                if (index < items.size() && !items.get(index).isEmpty()) {
                    ItemStack stack = items.get(index);
                    context.drawItem(stack, slotX + 1, slotY + 1);
                    context.drawStackOverlay(textRenderer, stack, slotX + 1, slotY + 1);
                }
            }
        }
    }

    /**
     * Checks if an ItemStack is a shulker box (any color).
     */
    public static boolean isShulkerBox(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        String id = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
        return id.contains("shulker_box");
    }
}
