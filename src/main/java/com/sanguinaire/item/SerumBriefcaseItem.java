package com.sanguinaire.item;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.menu.BriefcaseItemHandler;
import com.sanguinaire.menu.SerumBriefcaseMenu;
import com.sanguinaire.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Portable storage for serums and Empty Syringes. Right-click to open.
 * <p>
 * The menu is opened on the server through {@link Player#openMenu}; the hand used is sent to the client so
 * both sides build an identical menu bound to the same inventory slot.
 * <p>
 * Takes only its own enchantments (table or anvil): Tough Case (+{@value #TOUGH_CASE_ARMOR} armor in the offhand),
 * Serum Gamble and Brief Management (see {@code SanguinaireEnchantment}).
 */
public class SerumBriefcaseItem extends Item {
    public static final int TOUGH_CASE_ARMOR = 10;
    private static final net.minecraft.resources.ResourceLocation TOUGH_CASE_ID =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Sanguinaire.MOD_ID, "tough_case");
    private static final net.minecraft.world.item.component.ItemAttributeModifiers TOUGH_CASE_MODIFIERS =
            net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,
                            new net.minecraft.world.entity.ai.attributes.AttributeModifier(TOUGH_CASE_ID, TOUGH_CASE_ARMOR,
                                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                            net.minecraft.world.entity.EquipmentSlotGroup.OFFHAND)
                    .build();

    public SerumBriefcaseItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(
                    new SimpleMenuProvider((containerId, inventory, p) -> new SerumBriefcaseMenu(containerId, inventory, hand),
                            stack.getHoverName()),
                    buffer -> buffer.writeEnum(hand));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.8F, 0.8F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Tough Case: armor while carried in the offhand (shown by vanilla as "When in Off Hand: +10 Armor"). */
    @Override
    public net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        if (com.sanguinaire.registry.ModEnchantments.has(stack, com.sanguinaire.registry.ModEnchantments.TOUGH_CASE)) {
            return TOUGH_CASE_MODIFIERS;
        }
        return super.getDefaultAttributeModifiers(stack);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 10; // like iron
    }

    // Which enchantments fit is set by the item tag sanguinaire:enchantable/briefcase used by the
    // enchantment JSON files, so the briefcase takes only its own three enchantments.

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int serums = 0;
        int syringes = 0;
        for (ItemStack content : BriefcaseItemHandler.readContents(stack)) {
            if (content.is(ModItems.SERUM.get())) {
                serums += content.getCount();
            } else if (content.is(ModItems.EMPTY_SYRINGE.get())) {
                syringes += content.getCount();
            }
        }
        if (serums == 0 && syringes == 0) {
            tooltip.add(Component.translatable("tooltip." + Sanguinaire.MOD_ID + ".serum_briefcase.empty")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (serums > 0) {
            tooltip.add(Component.translatable("tooltip." + Sanguinaire.MOD_ID + ".serum_briefcase.serums", serums)
                    .withStyle(ChatFormatting.DARK_RED));
        }
        if (syringes > 0) {
            tooltip.add(Component.translatable("tooltip." + Sanguinaire.MOD_ID + ".serum_briefcase.syringes", syringes)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
