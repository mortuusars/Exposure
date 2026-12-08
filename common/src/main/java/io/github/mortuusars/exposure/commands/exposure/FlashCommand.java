package io.github.mortuusars.exposure.commands.exposure;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.block.FlashBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class FlashCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("flash")
              .then(Commands.literal("debug")
                    .executes(context -> toggleDebug(context.getSource())))
              .then(Commands.argument("entity", EntityArgument.entity())
                    .executes(context -> place(context.getSource(),
                          EntityArgument.getEntity(context, "entity"), 45, 16, 3))
                    .then(Commands.argument("spread", DoubleArgumentType.doubleArg(1, 90))
                          .executes(context -> place(context.getSource(),
                                EntityArgument.getEntity(context, "entity"),
                                DoubleArgumentType.getDouble(context, "spread"),
                                16,
                                3))
                          .then(Commands.argument("power", DoubleArgumentType.doubleArg(1, 64))
                                .executes(context -> place(context.getSource(),
                                      EntityArgument.getEntity(context, "entity"),
                                      DoubleArgumentType.getDouble(context, "spread"),
                                      DoubleArgumentType.getDouble(context, "power"),
                                      3))
                                .then(Commands.argument("step", DoubleArgumentType.doubleArg(1, 16))
                                      .executes(context -> place(context.getSource(),
                                            EntityArgument.getEntity(context, "entity"),
                                            DoubleArgumentType.getDouble(context, "spread"),
                                            DoubleArgumentType.getDouble(context, "power"),
                                            DoubleArgumentType.getDouble(context, "step")))))));
    }

    private static int place(CommandSourceStack source, Entity entity, double spread, double power, double step) {
        Exposure.Blocks.FLASH.get().place(source.getLevel(), entity.getEyePosition(), entity.getLookAngle(), spread, power, step);
        return 0;
    }

    private static int toggleDebug(CommandSourceStack source) {
        FlashBlock.DEBUG = !FlashBlock.DEBUG;
        source.sendSuccess(() -> Component.literal("Flash debug mode ")
              .append(Component.literal(FlashBlock.DEBUG ? "ENABLED" : "DISABLED")
                    .withStyle(FlashBlock.DEBUG ? ChatFormatting.GREEN : ChatFormatting.RED)), true);
        return 0;
    }
}
