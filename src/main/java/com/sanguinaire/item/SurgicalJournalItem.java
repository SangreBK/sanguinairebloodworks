package com.sanguinaire.item;

import com.sanguinaire.client.ClientHooks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * The Research Journal. Right-click to read it. The journal shows the reader's <em>own</em> research (stored on
 * the player, not the book), so handing someone your journal never shares your discoveries.
 */
public class SurgicalJournalItem extends Item {

    public SurgicalJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Heard by everyone nearby, like flipping open a book.
        level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level.isClientSide()) {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                ClientHooks.openSurgicalJournal();
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
