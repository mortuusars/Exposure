package io.github.mortuusars.exposure.world.entity.viewfinder;

import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class ControlledViewfinder {
    protected final ViewfinderOperator operator;
    protected final ViewfinderHolder holder;

    public ControlledViewfinder(ViewfinderOperator operator, ViewfinderHolder holder) {
        this.operator = operator;
        this.holder = holder;
    }

    public ViewfinderOperator getOperator() {
        return operator;
    }

    public ViewfinderHolder getHolder() {
        return holder;
    }

    public abstract ItemStack getItem();

    public abstract void open();

    public abstract void close();

    public abstract void activate(@Nullable Player player);

    public abstract boolean stillValid(Player player);

    public abstract Packet createClientboundPacket();
}
