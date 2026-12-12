package io.github.mortuusars.exposure.world.item.camera;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.item.FilmRollItem;
import io.github.mortuusars.exposure.world.item.component.ImmutableItemStack;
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

public record CameraAttachment<T>(ResourceLocation id,
                                  DataComponentType<ImmutableItemStack> component,
                                  Predicate<ItemStack> validItems,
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

    // --

    public CameraAttachment(ResourceLocation id,
                            DataComponentType<ImmutableItemStack> component,
                            Predicate<ItemStack> validItems,
                            Class<T> itemType,
                            Supplier<Integer> maxCount,
                            SoundEffect insertedSound,
                            SoundEffect removedSound) {
        this(id, component, validItems, itemType, maxCount, Optional.of(insertedSound), Optional.of(removedSound));
    }

    // --

    /**
     * ImmutableItemStack works with copies, so don't forget to call {@link CameraAttachment#set(ItemStack, ItemStack)} to apply any changes.
     */
    public ImmutableItemStack get(ItemStack stack) {
        return stack.getOrDefault(component, ImmutableItemStack.EMPTY);
    }

    /**
     * @return {@code true} If the stack was actually changed.
     */
    public boolean set(ItemStack stack, ItemStack attachment) {
        ImmutableItemStack old = get(stack);
        if (ItemStack.matches(old.get(), attachment)) {
            return false;
        }

        stack.set(component, attachment.isEmpty() ? null : new ImmutableItemStack(attachment));
        return true;
    }

    // --

    public boolean isPresent(ItemStack stack) {
        ImmutableItemStack immutableStack = get(stack);
        return !immutableStack.isEmpty() && itemType.isInstance(immutableStack.getItem());
    }

    public boolean isEmpty(ItemStack stack) {
        return !isPresent(stack);
    }

    public void ifPresent(ItemStack stack, Consumer<ItemStack> ifPresent) {
        ImmutableItemStack immutableStack = get(stack);
        if (itemType.isInstance(immutableStack.getItem())) {
            ifPresent.accept(immutableStack.get());
        }
    }

    public void ifPresent(ItemStack stack, BiConsumer<T, ItemStack> ifPresent) {
        ImmutableItemStack immutableStack = get(stack);
        if (itemType.isInstance(immutableStack.getItem())) {
            ifPresent.accept(itemType.cast(immutableStack.getItem()), immutableStack.get());
        }
    }

    public void ifPresentOrElse(ItemStack stack, BiConsumer<T, ItemStack> ifPresent, Runnable orElse) {
        ImmutableItemStack immutableStack = get(stack);
        if (itemType.isInstance(immutableStack.getItem())) {
            ifPresent.accept(itemType.cast(immutableStack.getItem()), immutableStack.get());
        } else {
            orElse.run();
        }
    }

    public <R> Optional<R> map(ItemStack stack, Function<ItemStack, R> mappingFunc) {
        return mapOrElse(stack, (st) -> Optional.of(mappingFunc.apply(st)), Optional.empty());
    }

    public <R> Optional<R> map(ItemStack stack, BiFunction<T, ItemStack, R> mappingFunc) {
        return mapOrElse(stack, (it, st) -> Optional.of(mappingFunc.apply(it, st)), Optional.empty());
    }

    public <R> R mapOrElse(ItemStack stack, Function<ItemStack, R> ifPresentMappingFunc, R orElse) {
        ImmutableItemStack immutableStack = get(stack);
        return itemType.isInstance(immutableStack.getItem())
              ? ifPresentMappingFunc.apply(immutableStack.get())
              : orElse;
    }

    public <R> R mapOrElse(ItemStack stack, BiFunction<T, ItemStack, R> ifPresentMappingFunc, R orElse) {
        ImmutableItemStack immutableStack = get(stack);
        return itemType.isInstance(immutableStack.getItem())
              ? ifPresentMappingFunc.apply(itemType.cast(immutableStack.getItem()), immutableStack.get())
              : orElse;
    }

    public <R> R mapOrElseGet(ItemStack stack, Function<ItemStack, R> ifPresentMappingFunc, Supplier<R> orElseSupplier) {
        ImmutableItemStack immutableStack = get(stack);
        return itemType.isInstance(immutableStack.getItem())
              ? ifPresentMappingFunc.apply(immutableStack.get())
              : orElseSupplier.get();
    }

    public <R> R mapOrElseGet(ItemStack stack, BiFunction<T, ItemStack, R> ifPresentMappingFunc, Supplier<R> orElseSupplier) {
        ImmutableItemStack immutableStack = get(stack);
        return itemType.isInstance(immutableStack.getItem())
              ? ifPresentMappingFunc.apply(itemType.cast(immutableStack.getItem()), immutableStack.get())
              : orElseSupplier.get();
    }

    public void update(ItemStack stack, BiFunction<T, ItemStack, ItemStack> updater) {
        ifPresent(stack, (i, s) -> set(stack, updater.apply(i, s)));
    }

    public void updateOrElse(ItemStack stack, BiFunction<T, ItemStack, ItemStack> updater, Runnable orElse) {
        ifPresentOrElse(stack, (i, s) -> set(stack, updater.apply(i, s)), orElse);
    }

    // --

    public boolean accepts(ItemStack stack) {
        return validItems.test(stack);
    }

    public void playInsertSoundSided(Entity entity) {
        insertedSound().ifPresent(sound ->
              Sound.playUniqueSided(Integer.toString(entity.getId()), entity, sound, SoundSource.PLAYERS));
    }

    public void playRemoveSoundSided(Entity entity) {
        removedSound().ifPresent(sound ->
              Sound.playUniqueSided(Integer.toString(entity.getId()), entity, sound, SoundSource.PLAYERS));
    }

    // --

    @Override
    public @NotNull String toString() {
        return "CameraAttachment{id='" + id + "'}";
    }
}
