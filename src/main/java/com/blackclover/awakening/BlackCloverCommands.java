package com.blackclover.awakening;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** /blackclover stats  y  /blackclover reset <jugador>  (solo operadores). */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID)
public class BlackCloverCommands {

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("blackclover")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("stats").executes(BlackCloverCommands::stats))
                .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(BlackCloverCommands::reset))));
    }

    private static int stats(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        AwakeningStats stats = AwakeningStats.get(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.blackclover.stats.header",
                stats.total(), stats.hardPityTriggers()), false);
        for (GrimoireType type : GrimoireType.values()) {
            int count = stats.count(type);
            double percent = stats.total() == 0 ? 0.0D : 100.0D * count / stats.total();
            source.sendSuccess(() -> Component.literal(String.format(" - %d hojas: %d (%.1f%%)", type.leaves, count, percent)), false);
        }
        return stats.total();
    }

    private static int reset(CommandContext<CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        AwakeningManager.forget(target);
        AwakeningData.reset(target);
        context.getSource().sendSuccess(() -> Component.translatable("command.blackclover.reset", target.getDisplayName()), true);
        return 1;
    }
}
