package io.github.mortuusars.exposure.world.item.camera;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.item.FilmRollItem;
import io.github.mortuusars.exposure.world.item.component.StoredItemStack;
import io.github.mortuusars.exposure.world.sound.Sound;
import io.github.mortuusars.exposure.world.sound.SoundEffect;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.*;

/**
 * ItemStacks gotten from this class should NOT be modified under any circumstances.
 * Copy ItemStack and set with {@link CameraAttachment#set(ItemStack, ItemStack)}.
 */
public record CameraAttachment<T extends Item>(ResourceLocation id,
                                               DataComponentType<StoredItemStack> component,
                                               Predicate<ItemStack> itemPredicate,
                                               Class<T> itemType,
                                               Supplier<Integer> maxCount,
                                               Optional<SoundEffect> insertedSound,
                                               Optional<SoundEffect> removedSound) {
    public static final CameraAttachment<FilmRollItem> FILM = new CameraAttachment<>(
            Exposure.resource("film"),
            Exposure.DataComponents.FILM,
            stack -> stack.getItem() instanceof FilmRollItem,
            FilmRollItem.class,
            () -> 1,
            new SoundEffect(Exposure.SoundEvents.CAMERA_FILM_INSERT, 0.9F, 1F),
            new SoundEffect(Exposure.SoundEvents.CAMERA_FILM_REMOVE, 0.7F, 1F));
    public static final CameraAttachment<Item> FLASH = new CameraAttachment<>(
            Exposure.resource("flash"),
            Exposure.DataComponents.FLASH,
            stack -> stack.is(Exposure.Tags.Items.FLASHES),
            Item.class,
            () -> 1,
            new SoundEffect(Exposure.SoundEvents.CAMERA_FLASH_INSERT, 0.6F, 1.15F),
            new SoundEffect(Exposure.SoundEvents.CAMERA_FLASH_REMOVE, 0.35F, 0.95F));
    public static final CameraAttachment<Item> LENS = new CameraAttachment<>(
            Exposure.resource("lens"),
            Exposure.DataComponents.LENS,
            stack -> stack.is(Exposure.Tags.Items.LENSES),
            Item.class,
            () -> 1,
            new SoundEffect(Exposure.SoundEvents.CAMERA_LENS_INSERT),
            new SoundEffect(Exposure.SoundEvents.CAMERA_LENS_REMOVE));
    public static final CameraAttachment<Item> FILTER = new CameraAttachment<>(
            Exposure.resource("filter"),
            Exposure.DataComponents.FILTER,
            stack -> stack.is(Exposure.Tags.Items.FILTERS),
            Item.class,
            () -> 1,
            new SoundEffect(Exposure.SoundEvents.CAMERA_FILTER_INSERT),
            new SoundEffect(Exposure.SoundEvents.CAMERA_FILTER_REMOVE, 0.5F));
    public static final CameraAttachment<Item> MUFFLING = new CameraAttachment<>(
          Exposure.resource("muffling"),
          Exposure.DataComponents.MUFFLING,
          stack -> stack.is(Exposure.Tags.Items.MUFFLING),
          Item.class,
          () -> 1,
          new SoundEffect(() -> SoundEvents.WOOL_PLACE, 0.6F, 1.15F),
          new SoundEffect(() -> SoundEvents.WOOL_BREAK, 0.35F, 0.95F));

    public CameraAttachment(ResourceLocation id,
                            DataComponentType<StoredItemStack> component,
                            Predicate<ItemStack> itemPredicate,
                            Class<T> itemType,
                            Supplier<Integer> maxCount,
                            SoundEffect insertedSound,
                            SoundEffect removedSound) {
        this(id, component, itemPredicate, itemType, maxCount, Optional.of(insertedSound), Optional.of(removedSound));
    }

    public CameraAttachment(ResourceLocation id,
                            DataComponentType<StoredItemStack> component,
                            Predicate<ItemStack> itemPredicate,
                            Class<T> itemType,
                            Supplier<Integer> maxCount) {
        this(id, component, itemPredicate, itemType, maxCount, Optional.empty(), Optional.empty());
    }

    public boolean matches(ItemStack stack) {
        return itemPredicate.test(stack);
    }

    public boolean isPresent(ItemStack stack) {
        StoredItemStack storedItemStack = get(stack);
        return !storedItemStack.isEmpty() && itemType.isInstance(storedItemStack.getItem());
    }

    public boolean isEmpty(ItemStack stack) {
        return !isPresent(stack);
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public StoredItemStack get(ItemStack stack) {
        return stack.getOrDefault(component, StoredItemStack.EMPTY);
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public CameraAttachment<T> ifPresent(ItemStack stack, BiConsumer<T, ItemStack> ifPresent) {
        StoredItemStack storedItemStack = get(stack);
        if (itemType.isInstance(storedItemStack.getItem())) {
            ifPresent.accept(itemType.cast(storedItemStack.getItem()), storedItemStack.getForReading());
        }
        return this;
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public CameraAttachment<T> ifPresent(ItemStack stack, Consumer<ItemStack> ifPresent) {
        StoredItemStack storedItemStack = get(stack);
        if (itemType.isInstance(storedItemStack.getItem())) {
            ifPresent.accept(storedItemStack.getForReading());
        }
        return this;
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public CameraAttachment<T> orElse(ItemStack stack, Runnable orElse) {
        StoredItemStack storedItemStack = get(stack);
        if (!itemType.isInstance(storedItemStack.getItem())) {
            orElse.run();
        }
        return this;
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public CameraAttachment<T> ifPresentOrElse(ItemStack stack, BiConsumer<T, ItemStack> ifPresent, Runnable orElse) {
        return ifPresent(stack, ifPresent).orElse(stack, orElse);
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public <R> Optional<R> map(ItemStack stack, Function<ItemStack, R> mappingFunc) {
        return mapOrElse(stack, (st) -> Optional.of(mappingFunc.apply(st)), Optional::empty);
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public <R> Optional<R> map(ItemStack stack, BiFunction<T, ItemStack, R> mappingFunc) {
        return mapOrElse(stack, (it, st) -> Optional.of(mappingFunc.apply(it, st)), Optional::empty);
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public <R> R mapOrElse(ItemStack stack, Function<ItemStack, R> ifPresentMappingFunc, Supplier<R> orElseSupplier) {
        StoredItemStack storedItemStack = get(stack);
        return itemType.isInstance(storedItemStack.getItem())
                ? ifPresentMappingFunc.apply(storedItemStack.getForReading())
                : orElseSupplier.get();
    }

    /**
     * ItemStacks gotten from this method should NOT be modified under any circumstances.
     */
    public <R> R mapOrElse(ItemStack stack, BiFunction<T, ItemStack, R> ifPresentMappingFunc, Supplier<R> orElseSupplier) {
        StoredItemStack storedItemStack = get(stack);
        return itemType.isInstance(storedItemStack.getItem())
                ? ifPresentMappingFunc.apply(itemType.cast(storedItemStack.getItem()), storedItemStack.getForReading())
                : orElseSupplier.get();
    }

    public CameraAttachment<T> set(ItemStack stack, ItemStack attachment) {
        if (attachment.isEmpty()) {
            stack.remove(component);
        } else {
            stack.set(component, new StoredItemStack(attachment));
        }
        return this;
    }

    public void playInsertSoundSided(Entity entity) {
        insertedSound().ifPresent(sound ->
                Sound.playUniqueSided(Integer.toString(entity.getId()), entity, sound, SoundSource.PLAYERS));
    }

    public void playRemoveSoundSided(Entity entity) {
        removedSound().ifPresent(sound ->
                Sound.playUniqueSided(Integer.toString(entity.getId()), entity, sound, SoundSource.PLAYERS));
    }

    @Override
    public @NotNull String toString() {
        return "Attachment{id='" + id + "'}";
    }
}
