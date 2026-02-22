package com.example.containerpeek.client.mixin;

import com.example.containerpeek.client.ShulkerTooltipRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into HandledScreen to intercept rendering and add our shulker box
 * preview tooltip when hovering over shulker box items in any inventory screen.
 */
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    @Shadow
    protected Slot focusedSlot;

    /**
     * Inject at the end of the render method to draw our custom tooltip
     * on top of everything else.
     */
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (focusedSlot != null && focusedSlot.hasStack()) {
            ItemStack stack = focusedSlot.getStack();
            if (ShulkerTooltipRenderer.isShulkerBox(stack)) {
                ShulkerTooltipRenderer.renderShulkerPreview(context, stack, mouseX, mouseY);
            }
        }
    }
}
