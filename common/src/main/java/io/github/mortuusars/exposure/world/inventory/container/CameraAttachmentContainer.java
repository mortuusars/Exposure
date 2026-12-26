package io.github.mortuusars.exposure.world.inventory.container;

import com.google.common.base.Preconditions;
import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import io.github.mortuusars.exposure.world.item.component.ImmutableItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CameraAttachmentContainer implements Container {
    protected final List<List<CameraAttachment<?>>> slots;
    protected ItemAccess access;

    public CameraAttachmentContainer(List<List<CameraAttachment<?>>> slots, ItemAccess access) {
        Preconditions.checkArgument(slots.stream().noneMatch(List::isEmpty),
              "slots list contains an empty mapping. Each slot should have at least one attachment type associated with it.");
        this.slots = slots;
        this.access = access;
    }

    @Override
    public int getContainerSize() {
        return slots.size();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        if (slot >= 0 && slot < slots.size()) {
            for (CameraAttachment<?> type : slots.get(slot)) {
                ImmutableItemStack stack = type.get(access.getStack());
                if (stack.isPresent()) {
                    return stack.get();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        if (amount > 0 && slot >= 0 && slot < slots.size()) {
            for (CameraAttachment<?> type : slots.get(slot)) {
                ImmutableItemStack attachmentStack = type.get(access.getStack());
                if (attachmentStack.isPresent()) {
                    ItemStack original = attachmentStack.get();
                    ItemStack removed = original.split(amount);

                    type.set(access.getStack(), original);
                    setChanged();
                    return removed;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (slot >= 0 && slot < slots.size()) {
            for (CameraAttachment<?> type : slots.get(slot)) {
                ImmutableItemStack attachmentStack = type.get(access.getStack());
                if (attachmentStack.isPresent()) {
                    return attachmentStack.get();
                    //TODO: should it remove the component? or not?
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= slots.size()) {
            return;
        }

        // First try to set into matching type
        for (CameraAttachment<?> type : slots.get(slot)) {
            if (type.accepts(stack)) {
                type.set(access.getStack(), stack);
                removeOtherAttachmentsFromSameSlot(slot, type);
                setChanged();
                return;
            }
        }

        // Set the first type if suitable wasn't found.
        // This also executes when the stack is empty.
        // (Ideally, for non-empty stacks, this should never be called, but in case it is - this should prevent the stack from being voided)
        CameraAttachment<?> firstType = slots.get(slot).getFirst();
        firstType.set(access.getStack(), stack);
        removeOtherAttachmentsFromSameSlot(slot, firstType);
        setChanged();
    }

    public record Result(@Nullable CameraAttachment<?> type, ItemStack returnStack) {
        public static Result fail() {
            return new Result(null, ItemStack.EMPTY);
        }
    }

    public Result extract(int slot) {
        ItemStack stack = access.getStack();
        if (slot >= 0 && slot < slots.size()) {
            for (CameraAttachment<?> type : slots.get(slot)) {
                ImmutableItemStack attachmentStack = type.get(stack);
                if (attachmentStack.isPresent()) {
                    type.set(stack, ItemStack.EMPTY);
                    setChanged();
                    return new Result(type, attachmentStack.get());
                }
            }
        }
        return new Result(null, ItemStack.EMPTY);
    }

    public Result insertOrSwap(ItemStack insertedStack) {
        ItemStack stack = access.getStack();
        for (int i = 0; i < slots.size(); i++) {
            for (CameraAttachment<?> type : slots.get(i)) {
                if (!type.accepts(insertedStack)) {
                    continue; // Doesn't accept
                }

                ImmutableItemStack storedStack = type.get(stack);
                if (storedStack.isPresent()
                      && !ItemStack.isSameItemSameComponents(storedStack.get(), insertedStack)) {
                    if (hasOtherAttachmentsInSameSlot(i, type)) {
                        continue; // Cannot add to already stored and cannot swap it
                    }

                    int maxCount = type.maxCount().get();
                    if (insertedStack.getCount() > maxCount) {
                        continue; // Cannot swap, remainder is present
                    }

                    type.set(stack, insertedStack);
                    return new Result(type, storedStack.get()); // Swap
                }

                int maxCount = type.maxCount().get();
                int availableCount = Math.max(0, maxCount - storedStack.get().getCount());
                if (availableCount == 0) {
                    continue; // No space
                }

                if (availableCount < insertedStack.getCount() && storedStack.isPresent() && hasOtherAttachmentsInSameSlot(i, type)) {
                    continue; // Have remainder, but other attachment is also present (which would need to be returned as well)
                }

                ItemStack newStoredStack = insertedStack.split(availableCount);
                newStoredStack.setCount(newStoredStack.getCount() + storedStack.get().getCount());
                type.set(stack, newStoredStack);

                List<ImmutableItemStack> removedFromSameSlot = removeOtherAttachmentsFromSameSlot(i, type);

                setChanged();

                if (!insertedStack.isEmpty()) {
                    assert removedFromSameSlot.isEmpty();
                    return new Result(type, insertedStack); // Return remainer
                } else {
                    ItemStack removedStack = removedFromSameSlot.stream()
                          .findFirst()
                          .map(ImmutableItemStack::get)
                          .orElse(ItemStack.EMPTY);
                    return new Result(type, removedStack); // Or swapped
                }
            }
        }
        return Result.fail();
    }

    protected boolean hasOtherAttachmentsInSameSlot(int slot, CameraAttachment<?> excludedType) {
        if (slot < 0 || slot >= slots.size()) {
            return false;
        }

        ItemStack stack = access.getStack();
        for (CameraAttachment<?> type : slots.get(slot)) {
            if (type != excludedType && type.get(stack).isPresent()) {
                return true;
            }
        }
        return false;
    }

    protected List<ImmutableItemStack> removeOtherAttachmentsFromSameSlot(int slot, CameraAttachment<?> excludedType) {
        List<ImmutableItemStack> removed = new ArrayList<>();
        if (slot >= 0 && slot < slots.size()) {
            for (CameraAttachment<?> type : slots.get(slot)) {
                if (type != excludedType) {
                    ItemStack stack = access.getStack();
                    ImmutableItemStack storedStack = type.get(stack);
                    if (storedStack.isPresent()) {
                        removed.add(storedStack);
                        type.set(stack, ItemStack.EMPTY);
                    }
                }
            }
        }
        return removed;
    }

    @Override
    public void clearContent() {
        ItemStack cameraStack = access.getStack();
        for (List<CameraAttachment<?>> types : slots) {
            for (CameraAttachment<?> type : types) {
                type.set(cameraStack, ItemStack.EMPTY);
            }
        }
        setChanged();
    }

    @Override
    public void setChanged() {

    }

    @Override
    public boolean stillValid(Player player) {
        return access.stillValid(player);
    }
}
