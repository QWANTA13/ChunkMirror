package ru.chunkmirror;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MirrorCommands {

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("chunkmirror")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("on")
                                .executes(ctx -> {
                                    ChunkMirror.enabled = true;
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable("message.chunkmirror.enabled"),
                                            true);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("off")
                                .executes(ctx -> {
                                    ChunkMirror.enabled = false;
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable("message.chunkmirror.disabled"),
                                            true);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("toggle")
                                .executes(ctx -> {
                                    ChunkMirror.enabled = !ChunkMirror.enabled;
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable(
                                                    ChunkMirror.enabled
                                                            ? "message.chunkmirror.enabled"
                                                            : "message.chunkmirror.disabled"),
                                            true);
                                    return Command.SINGLE_SUCCESS;
                                }))
        );
    }
}
