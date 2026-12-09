package io.github.mortuusars.exposure.world.inventory.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record CameraTooltip(ItemStack stack) implements TooltipComponent {}
