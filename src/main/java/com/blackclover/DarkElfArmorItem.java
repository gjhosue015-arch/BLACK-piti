package com.blackclover;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class DarkElfArmorItem extends ArmorItem {

    public DarkElfArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterial.DARK_ELF, type, new Item.Properties());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackclover.dark_elf_armor.1").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.blackclover.dark_elf_armor.2").withStyle(ChatFormatting.GRAY));
    }
}
