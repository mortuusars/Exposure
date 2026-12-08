package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.block.FlashBlock;
import io.github.mortuusars.exposure.world.item.camera.FlashComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FlashStand extends EquipmentStand /*implements RotatableEquipmentStand*/ {
    protected static final EntityDataAccessor<Integer> DATA_ID_COOLDOWN_TIME =
          SynchedEntityData.defineId(FlashStand.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_ID_COOLDOWN =
          SynchedEntityData.defineId(FlashStand.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> DATA_ID_PRIMED =
          SynchedEntityData.defineId(FlashStand.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> DATA_ID_LIT_TIME =
          SynchedEntityData.defineId(FlashStand.class, EntityDataSerializers.INT);

    protected ItemStack placedItem = ItemStack.EMPTY;

    public FlashStand(EntityType<? extends EquipmentStand> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_COOLDOWN_TIME, 0);
        builder.define(DATA_ID_COOLDOWN, 0);
        builder.define(DATA_ID_PRIMED, true);
        builder.define(DATA_ID_LIT_TIME, 0);
    }

    // -- Cooldown

    public int getCooldownTime() {
        return getEntityData().get(DATA_ID_COOLDOWN_TIME);
    }

    public void setCooldownTime(int cooldown) {
        getEntityData().set(DATA_ID_COOLDOWN_TIME, cooldown);
    }

    public int getCooldown() {
        return getEntityData().get(DATA_ID_COOLDOWN);
    }

    public void setCooldown(int cooldown) {
        getEntityData().set(DATA_ID_COOLDOWN, cooldown);
    }

    public void startCooldown(int cooldown) {
        setCooldownTime(cooldown);
        setCooldown(cooldown);
    }

    public boolean isOnCooldown() {
        return getCooldown() > 0;
    }

    public float getCooldownPercent() {
        float cooldownTime = getCooldownTime();
        float cooldown = getCooldown();
        return Mth.clamp(cooldown / cooldownTime, 0.0F, 1.0F);
    }

    // -- State

    public boolean isLit() {
        return getLitTime() > 0;
    }

    public int getLitTime() {
        return getEntityData().get(DATA_ID_LIT_TIME);
    }

    public void setLitTime(int ticks) {
        getEntityData().set(DATA_ID_LIT_TIME, ticks);
    }

    public boolean isPrimed() {
        return getEntityData().get(DATA_ID_PRIMED) && !isOnCooldown() && !isLit();
    }

    public void setPrimed(boolean primed) {
        getEntityData().set(DATA_ID_PRIMED, primed);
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

    // --

    @Override
    public void tick() {
        super.tick();

        int cooldown = getCooldown();
        if (cooldown > 0) {
            setCooldown(cooldown - 1);
        }

        int litTime = getLitTime();
        if (litTime > 0) {
            setLitTime(litTime - 1);
        }
    }

//    @Override
//    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
//        this.setPos(x, y, z);
//        // this method is called when client receives packet from server,
//        // and it makes camera rotation jump around and be janky.
//        // we sync rotations manually instead
//        // this.setRot(yRot, xRot);
//    }

    // -- Interact

    @Override
    protected @NotNull InteractionResult handleRegularInteraction(Player player, InteractionHand hand) {
        if (!isClientSide()) {
            setRot(player.getYRot(), player.getXRot());
        }
        player.level().playSound(player, this, Exposure.SoundEvents.CAMERA_DIAL_CLICK.get(), SoundSource.PLAYERS, 1, 1);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult handleSneakingInteraction(Player player, InteractionHand hand) {
        if (!isClientSide()) {
            setPrimed(!isPrimed());
        }
        player.level().playSound(player, this, Exposure.SoundEvents.CAMERA_GENERIC_CLICK.get(), SoundSource.PLAYERS, 1, 1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean activate(@Nullable Player player) {
        if (isOnCooldown()) {
            return false;
        }

        if (level() instanceof ServerLevel level) {
            FlashComponent flash = new FlashComponent();
            ServerPlayer owner = player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
            if (flash.fire(level, getEyePosition(), getLookAngle(), owner, this, 45, 24)) {
                startCooldown(flash.getCooldown());
                setLitTime(FlashBlock.LIFETIME_TICKS);
            }
        }

        return true;
    }

    @Override
    public boolean activate() {
        return activate(null);
    }

    // -- Save/Load

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("CooldownTime", getCooldownTime());
        tag.putInt("Cooldown", getCooldown());
        if (isPrimed()) {
            tag.putBoolean("Primed", true);
        }
        if (getLitTime() > 0) {
            tag.putInt("LitTime", getLitTime());
        }

        if (!getItem().isEmpty()) {
            tag.put("Item", getItem().save(registryAccess()));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        setCooldownTime(tag.getInt("CooldownTime"));
        setCooldown(tag.getInt("Cooldown"));
        setPrimed(tag.getBoolean("Primed"));
        setLitTime(tag.getInt("LitTime"));

        setItem(ItemStack.parseOptional(registryAccess(), tag.getCompound("Item")));
    }
}
