package io.github.mortuusars.exposure.world.entity.viewfinder;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public abstract class ControlledViewfinderInHand extends ControlledViewfinder {
    protected InteractionHand hand;

    public ControlledViewfinderInHand(ViewfinderOperator operator, ViewfinderHolder holder, InteractionHand hand) {
        super(operator, holder);
        this.hand = hand;
    }

    public InteractionHand getHand() {
        return hand;
    }

    // --

    @Override
    public ItemStack getItem() {
        return ((LivingEntity) holder).getItemInHand(hand);
    }
}
