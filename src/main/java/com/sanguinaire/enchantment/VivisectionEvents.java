package com.sanguinaire.enchantment;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.bodypart.BodyPartDropTable;
import com.sanguinaire.item.SurgicalSawItem;
import com.sanguinaire.registry.ModEnchantments;
import com.sanguinaire.research.ResearchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.List;

/** Applies Vivisection's bonus on direct melee hits with an enchanted Surgical Saw. Server only. */
@EventBusSubscriber(modid = Sanguinaire.MOD_ID)
public final class VivisectionEvents {
    /** Vivisection: +9 damage against creatures whose every specimen the wielder has researched. */
    public static final float BONUS_DAMAGE = 9.0F;

    private VivisectionEvents() {
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getSource().getDirectEntity() != player) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof SurgicalSawItem)
                || ModEnchantments.getLevel(weapon, ModEnchantments.VIVISECTION) <= 0) {
            return;
        }
        if (isFullyResearched(player, event.getEntity().getType())) {
            event.setAmount(event.getAmount() + BONUS_DAMAGE);
        }
    }

    /** True if the creature has specimens and the player has researched every one of them (its journal entry is complete). */
    public static boolean isFullyResearched(Player player, EntityType<?> type) {
        List<BodyPartDropTable.Entry> entries = BodyPartDropTable.getEntries(type);
        if (entries == null || entries.isEmpty()) {
            return false;
        }
        for (BodyPartDropTable.Entry entry : entries) {
            if (!ResearchManager.isResearched(player, entry.item().get())) {
                return false;
            }
        }
        return true;
    }
}
