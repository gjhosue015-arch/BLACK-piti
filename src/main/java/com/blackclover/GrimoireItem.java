package com.blackclover;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class GrimoireItem extends Item {
    private final GrimoireType type;

    public GrimoireItem(GrimoireType type) {
        super(new Item.Properties().stacksTo(1).rarity(type.rarity));
        this.type = type;
    }

    public GrimoireType getType() {
        return type;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // brillo magico
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.leaves", type.leaves).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blackclover.aura." + type.id).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
