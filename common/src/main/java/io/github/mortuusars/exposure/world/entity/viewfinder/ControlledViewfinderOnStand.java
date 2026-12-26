package io.github.mortuusars.exposure.world.entity.viewfinder;

import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundViewfinderOnStandOpenPacket;
import io.github.mortuusars.exposure.world.entity.stand.ViewfinderStand;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ControlledViewfinderOnStand extends ControlledViewfinder {
    protected final ViewfinderStand stand;

    public ControlledViewfinderOnStand(ViewfinderOperator operator, ViewfinderStand stand) {
        super(operator, stand);
        this.stand = stand;
    }

    @Override
    public ViewfinderStand getHolder() {
        return stand;
    }

    public ViewfinderStand getStand() {
        return stand;
    }

    @Override
    public ItemStack getItem() {
        return getStand().getItem();
    }

    @Override
    public void open() {
        getStand().openViewfinder(operator);
    }

    @Override
    public void close() {
        getStand().closeViewfinder();
    }

    @Override
    public void activate(@Nullable Player player) {
        getStand().activate(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return getStand().stillValid(player);
    }

    @Override
    public Packet createClientboundPacket() {
        return new ClientboundViewfinderOnStandOpenPacket(getOperator().asOperatorEntity().getId(), getStand().getId());
    }
}
