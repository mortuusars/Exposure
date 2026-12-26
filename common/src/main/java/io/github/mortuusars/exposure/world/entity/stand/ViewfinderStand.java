package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderHolder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public abstract class ViewfinderStand extends EquipmentStand implements ViewfinderHolder, PreciselyRotatableEntity {
    protected static final EntityDataAccessor<ItemStack> DATA_ID_ITEM =
          SynchedEntityData.defineId(ViewfinderStand.class, EntityDataSerializers.ITEM_STACK);
    protected static final EntityDataAccessor<Integer> DATA_ID_OPERATOR_ID =
          SynchedEntityData.defineId(ViewfinderStand.class, EntityDataSerializers.INT);

    public ViewfinderStand(EntityType<? extends EquipmentStand> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_ITEM, ItemStack.EMPTY);
        builder.define(DATA_ID_OPERATOR_ID, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
        if (dataAccessor.equals(DATA_ID_ITEM)) {
            getItem().setEntityRepresentation(this);
        }
    }

    // -- Item

    public ItemStack getItem() {
        return getEntityData().get(DATA_ID_ITEM);
    }

    public void setItem(ItemStack item) {
        getEntityData().set(DATA_ID_ITEM, item);
    }

    public void forceItemUpdateOnClient() {
        getEntityData().set(DATA_ID_ITEM, getItem(), true);
    }

    @Override
    protected ItemStack getPlacedItemToDrop() {
        return getItem();
    }

    @Override
    protected boolean shouldConvertToEmptyStand() {
        return getItem().isEmpty();
    }

    // -- Operator

    public int getOperatorId() {
        return getEntityData().get(DATA_ID_OPERATOR_ID);
    }

    public @Nullable ViewfinderOperator getOperator() {
        int id = getOperatorId();
        return id >= 0 && level().getEntity(id) instanceof ViewfinderOperator operator ? operator : null;
    }

    public void setOperator(@Nullable ViewfinderOperator operator) {
        int id = operator != null ? ((LivingEntity) operator).getId() : -1;
        getEntityData().set(DATA_ID_OPERATOR_ID, id);
    }

    // --

    public void openViewfinder(ViewfinderOperator operator) {
        if (!isClientSide()) {
            setOperator(operator);
            syncPreciseRotationToClients();
        }
        gameEvent(GameEvent.EQUIP);
    }

    public void closeViewfinder() {
        gameEvent(GameEvent.EQUIP);
        setOperator(null);
    }

    public boolean stillValid(Player player) {
        return !getItem().isEmpty()
              && getOperator() instanceof ViewfinderOperator operator
              && isInInteractionRange(operator.asOperatorEntity());
    }

    // --

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        setPos(x, y, z);
        if (!isClientSide() || this != ViewfinderInterface.getCurrentlyControlledStand()) {
            setRot(yRot, xRot);
        }
    }

//    @Override
//    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
//        setPos(x, y, z);
//        // this method is called when client receives packet from server,
//        // and it makes camera rotation jump around and be janky.
//        // we sync rotations manually instead
//        if (!isClientSide()) {
//            setRot(yRot, xRot);
//        }
//    }

    // -- Save/Load

    protected String getItemSaveKey() {
        return "Item";
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!getItem().isEmpty()) tag.put(getItemSaveKey(), getItem().save(registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setItem(ItemStack.parseOptional(registryAccess(), tag.getCompound(getItemSaveKey())));
    }
}
