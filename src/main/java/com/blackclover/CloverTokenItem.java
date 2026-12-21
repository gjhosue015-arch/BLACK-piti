package com.blackclover;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Clover Token: se gasta en el Altar de Despertar para volver a sortear un grimorio. */
public class CloverTokenItem extends Item {

    public CloverTokenItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(16));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.clover_token.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blackclover.clover_token.2").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
