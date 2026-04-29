package com.radiomod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.radiomod.block.RadioBlockEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class RadioCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("radioplay")
            .then(Commands.argument("url", StringArgumentType.greedyString())
                .executes(context -> playAudio(context, StringArgumentType.getString(context, "url"))))
        );

        dispatcher.register(Commands.literal("radiostop")
            .executes(RadioCommand::stopAudio)
        );
    }

    private static int playAudio(CommandContext<CommandSourceStack> context, String url) {
        Player player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("Solo jugadores pueden usar este comando"));
            return 0;
        }

        RadioBlockEntity radio = getTargetedRadio(player);
        if (radio == null) {
            context.getSource().sendFailure(Component.literal("§cDebes estar mirando una radio"));
            return 0;
        }

        radio.setAudioUrl(url);
        radio.playAudio();
        context.getSource().sendSuccess(() -> Component.literal("§a✓ Reproduciendo: " + url), false);
        return 1;
    }

    private static int stopAudio(CommandContext<CommandSourceStack> context) {
        Player player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("Solo jugadores pueden usar este comando"));
            return 0;
        }

        RadioBlockEntity radio = getTargetedRadio(player);
        if (radio == null) {
            context.getSource().sendFailure(Component.literal("§cDebes estar mirando una radio"));
            return 0;
        }

        radio.stopAudio();
        context.getSource().sendSuccess(() -> Component.literal("§c■ Audio detenido"), false);
        return 1;
    }

    private static RadioBlockEntity getTargetedRadio(Player player) {
        HitResult hitResult = player.pick(5.0, 0.0f, false);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos pos = blockHit.getBlockPos();
            Level level = player.level();
            
            if (level.getBlockEntity(pos) instanceof RadioBlockEntity radio) {
                return radio;
            }
        }
        return null;
    }
}
