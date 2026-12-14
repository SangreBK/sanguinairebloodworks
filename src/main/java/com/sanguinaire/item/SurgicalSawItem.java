package com.sanguinaire.item;

import com.sanguinaire.registry.ModEnchantments;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * The Surgical Saw. Killing a supported mob with it as the final hit yields an extra body part
 * (see {@link com.sanguinaire.event.BodyPartDropEvents}).
 * <p>
 * Stats from the design document:
 * <ul>
 *     <li>Attack Damage 3 (tooltip value): +2 on top of the player's base attack damage of 1.</li>
 *     <li>Attack Speed same as an Iron Axe: 0.9, i.e. -3.1 from the player's base of 4.0.</li>
 *     <li>Durability 100 (set in {@link com.sanguinaire.registry.ModItems}).</li>
 *     <li>Accepts only Sharpness, Mending and Unbreaking.</li>
 * </ul>
 */
public class SurgicalSawItem extends Item {
    private static final double ATTACK_DAMAGE_BONUS = 2.0D;
    private static final double ATTACK_SPEED_MODIFIER = -3.1D;
    /** Same enchantability as iron tools. */
    private static final int ENCHANTMENT_VALUE = 14;

    private static final ItemAttributeModifiers MODIFIERS = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE_BONUS,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED_MODIFIER,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();

    public SurgicalSawItem(Properties properties) {
        super(properties.attributes(MODIFIERS));
    }

    public static boolean isAllowedEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.SHARPNESS)
                || enchantment.is(Enchantments.UNBREAKING)
                || enchantment.is(Enchantments.MENDING)
                || enchantment.is(ModEnchantments.VIVISECTION);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTMENT_VALUE;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.IRON_INGOT);
    }

    /** Anvil (and any other) check: only the whitelisted enchantments fit. */
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return isAllowedEnchantment(enchantment);
    }

    /** Enchanting table check. Mending stays treasure-only, as in vanilla. */
    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return isAllowedEnchantment(enchantment);
    }
}
