package com.sanguinaire.mutation;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.item.VileCaneItem;
import com.sanguinaire.player.PlayerMutationData;
import com.sanguinaire.player.PlayerMutationProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;


/**
 * The Vile Cane's effects that depend on its bearer (see {@link VileCaneItem}): cane-mode step height and speed,
 * kept as transient attribute modifiers while a human holds the cane in cane mode in the main hand (attributes are
 * synced, so the client moves accordingly), and the sword-mode bonus damage from Weakened Hearts.
 */
@EventBusSubscriber(modid = Sanguinaire.MOD_ID)
public final class VileCaneEvents {
    private static final ResourceLocation STEP_UUID = Sanguinaire.id("vile_cane.step");
    private static final ResourceLocation SPEED_UUID = Sanguinaire.id("vile_cane.speed");
    /** 0.6 vanilla step + 0.4 = a full block. */
    private static final double STEP_BONUS = 0.4D;

    private VileCaneEvents() {
    }

    /** The cane in the main hand of a human (never while transformed), or empty. */
    public static ItemStack heldCane(Player player) {
        ItemStack stack = player.getMainHandItem();
        return stack.getItem() instanceof VileCaneItem && !TransformationManager.isTransformed(player) ? stack : ItemStack.EMPTY;
    }

    private static float weakenedHealth(Player player) {
        return PlayerMutationProvider.get(player).map(PlayerMutationData::getWeakenedHealth).orElse(0.0F);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack cane = heldCane(player);
        boolean caneMode = !cane.isEmpty() && !VileCaneItem.isSwordMode(cane);
        double speed = caneMode ? VileCaneItem.speedSteps(weakenedHealth(player)) * VileCaneItem.SPEED_PER_STEP_PERCENT / 100.0D : 0.0D;
        apply(player, Attributes.STEP_HEIGHT, STEP_UUID, caneMode ? STEP_BONUS : 0.0D,
                AttributeModifier.Operation.ADD_VALUE);
        apply(player, Attributes.MOVEMENT_SPEED, SPEED_UUID, speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    /** Keeps exactly one transient modifier with this amount (none for 0). */
    private static void apply(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.amount() == amount) {
            return;
        }
        if (current != null) {
            instance.removeModifier(id);
        }
        if (amount != 0.0D) {
            instance.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    /** Sword mode: +1 damage on a melee hit for every point (half heart) of Weakened Hearts. */
    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player) || !event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }
        ItemStack cane = heldCane(player);
        if (!cane.isEmpty() && VileCaneItem.isSwordMode(cane)) {
            event.setAmount(event.getAmount() + VileCaneItem.swordBonus(weakenedHealth(player)));
        }
    }
}
