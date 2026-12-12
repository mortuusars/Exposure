package io.github.mortuusars.exposure.world.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.*;

/**
 * ItemStacks normally cannot be used in DataComponentType because when the stack is changed
 * - it can change in more than one place and cause unwanted side effects.<br>
 * <br>
 * IMPORTANT:<br>
 * Empty ItemStacks are not allowed on the item, and will cause the game to crash.
 */
public final class ImmutableItemStack implements DataComponentHolder {
    public static final ImmutableItemStack EMPTY = new ImmutableItemStack(ItemStack.EMPTY);

    public static final Codec<ImmutableItemStack> CODEC = ItemStack.CODEC.xmap(ImmutableItemStack::new, ImmutableItemStack::get);
    public static final StreamCodec<RegistryFriendlyByteBuf, ImmutableItemStack> STREAM_CODEC = ItemStack.STREAM_CODEC.map(
            ImmutableItemStack::new,
            ImmutableItemStack::get
    );

    private final ItemStack stack;

    public ImmutableItemStack(ItemStack stack) {
        // Copying ensures that the stack would not be mutated after creation
        this.stack = stack.copy();
    }

    /**
     * Returns the copy, so mutate it as much as you want.
     */
    public ItemStack get() {
        // Even for frequent reads, copy() shouldn't cause too much overhead. Mojang thought of this,
        // so PatchedDataComponentMap is only copied when it actually changes, if I understood their code correctly.
        // Direct methods (like getCount(), has(), get()
        return stack.copy();
    }

    public Item getItem() {
        return stack.getItem();
    }

    public int getCount() {
        return stack.getCount();
    }

    @Override
    public @NotNull DataComponentMap getComponents() {
        return stack.getComponents();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public boolean isPresent() {
        return !stack.isEmpty();
    }

    public boolean matches(ItemStack other) {
        return ItemStack.matches(stack, other);
    }

    //TODO: more check methods from ItemStack can be copied for convenience

    // --

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ImmutableItemStack other) {
            return ItemStack.matches(stack, other.stack);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(stack);
    }

    @Override
    public String toString() {
        return "ImmutableItemStack{" +
                "stack=" + stack +
                '}';
    }
}
