package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.client.camera.CameraClient;
import io.github.mortuusars.exposure.client.input.Mouse;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class TelescopeStand extends EquipmentStand {
    protected ItemStack placedItem = ItemStack.EMPTY;

    public TelescopeStand(EntityType<? extends EquipmentStand> entityType, Level level) {
        super(entityType, level);
    }

    // --

    public ItemStack getItem() {
        return placedItem;
    }

    public void setItem(ItemStack item) {
        placedItem = item;
    }

    @Override
    protected ItemStack getPlacedItemToDrop() {
        return getItem();
    }

    @Override
    protected boolean shouldConvertToEmptyStand() {
        return getItem().isEmpty();
    }

    // -- Interact

    @Override
    protected @NotNull InteractionResult handleRegularInteraction(Player player, InteractionHand hand) {
        return scope(player, hand);
    }

    @Override
    protected InteractionResult handleSneakingInteraction(Player player, InteractionHand hand) {
        return scope(player, hand);
    }

    protected @NotNull InteractionResult scope(Player player, InteractionHand hand) {
        if (isClientSide()) {
            Minecrft.stopPlayerMovement();
            Mouse.setControlledStand(this);
            CameraClient.setCameraEntity(this);
        }

        player.level().playSound(player, this, SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1, 1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.setPos(x, y, z);
        if (this != Mouse.getControlledStand())
            this.setRot(yRot, xRot);
    }

    // -- Save/Load

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        if (!getItem().isEmpty()) {
            tag.put("Item", getItem().save(registryAccess()));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        setItem(ItemStack.parseOptional(registryAccess(), tag.getCompound("Item")));
    }
}
