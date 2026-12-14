package com.sanguinaire.registry;

import com.sanguinaire.item.VileCaneItem;
import com.sanguinaire.conscript.NullificationPotionItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.item.SerumBriefcaseItem;
import com.sanguinaire.item.BloodSampleItem;
import com.sanguinaire.item.EmptySyringeItem;
import com.sanguinaire.item.SerumItem;
import com.sanguinaire.item.SurgicalJournalItem;
import com.sanguinaire.item.SurgicalSawItem;
import com.sanguinaire.item.TornPageItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Sanguinaire.MOD_ID);

    /** Every special body-part material, in registration order. Must be declared before the body parts. */
    private static final List<DeferredItem<Item>> BODY_PART_LIST = new ArrayList<>();
    public static final List<DeferredItem<Item>> BODY_PARTS = Collections.unmodifiableList(BODY_PART_LIST);

    // ---- Tools & equipment -------------------------------------------------------------------------------------

    /** Durability 100 per the design document. */
    public static final DeferredItem<Item> SURGICAL_SAW = ITEMS.register("surgical_saw",
            () -> new SurgicalSawItem(new Item.Properties().durability(100)));

    /** Reusable and stackable. Sneak-use on a creature (or the air, for yourself) to draw blood. */
    public static final DeferredItem<Item> EMPTY_SYRINGE = ITEMS.register("empty_syringe",
            () -> new EmptySyringeItem(new Item.Properties().stacksTo(64)));

    /** One item for every blood sample; type, donor and bound effect are stored in NBT. */
    public static final DeferredItem<BloodSampleItem> BLOOD_SAMPLE = ITEMS.register("blood_sample",
            () -> new BloodSampleItem(new Item.Properties().stacksTo(1)));

    /** One item for every serum; the mutation is stored in NBT. Serums never stack. */
    public static final DeferredItem<SerumItem> SERUM = ITEMS.register("serum",
            () -> new SerumItem(new Item.Properties().stacksTo(1)));

    /** Research guide; reads the owner's own per-player research. */
    public static final DeferredItem<SurgicalJournalItem> SURGICAL_JOURNAL = ITEMS.register("surgical_journal",
            () -> new SurgicalJournalItem(new Item.Properties().stacksTo(1)));

    /** Uncommon research notes from Ancient Cities; unlock a utility serum's journal entry. */
    public static final DeferredItem<TornPageItem> TORN_PAGE = ITEMS.register("torn_page",
            () -> new TornPageItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<SerumBriefcaseItem> SERUM_BRIEFCASE = ITEMS.register("serum_briefcase",
            () -> new SerumBriefcaseItem(new Item.Properties().stacksTo(1)));

    /** Cane / sword for the heavily decayed. Durability 2000, repaired with gold. */
    public static final DeferredItem<VileCaneItem> VILE_CANE = ITEMS.register("vile_cane",
            () -> new VileCaneItem(new Item.Properties().durability(2000)));

    // ---- Conscripts ----------------------------------------------------------------------------------------------

    public static final DeferredItem<NullificationPotionItem> NULLIFICATION_POTION = ITEMS.register("nullification_potion",
            () -> new NullificationPotionItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<DeferredSpawnEggItem> CONSCRIPT_SPAWN_EGG = ITEMS.register("conscript_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CONSCRIPT, 0x3B4A5A, 0x8E2B2B, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ZOMBIFIED_CONSCRIPT_SPAWN_EGG = ITEMS.register("zombified_conscript_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ZOMBIFIED_CONSCRIPT, 0x3B4A5A, 0x5E8A4A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SANGUINE_LEECH_SPAWN_EGG = ITEMS.register("sanguine_leech_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SANGUINE_LEECH, 0x3A0D12, 0xB3202A, new Item.Properties()));

    // ---- Body parts ----------------------------------------------------------------------------------------------
    // Zombie family
    public static final DeferredItem<Item> FOUL_STOMACH = bodyPart("foul_stomach");
    public static final DeferredItem<Item> DECAYED_HEART = bodyPart("decayed_heart");
    public static final DeferredItem<Item> ROTTEN_BRAIN = bodyPart("rotten_brain");
    public static final DeferredItem<Item> DRIED_HEART = bodyPart("dried_heart");
    public static final DeferredItem<Item> SOAKED_HEART = bodyPart("soaked_heart");
    // Creeper
    public static final DeferredItem<Item> CREEPER_HEART = bodyPart("creeper_heart");
    public static final DeferredItem<Item> FUSE_SPINE = bodyPart("fuse_spine");
    public static final DeferredItem<Item> VOLATILE_FRONDS = bodyPart("volatile_fronds");
    // Phantom
    public static final DeferredItem<Item> INSOMNIA_EYE = bodyPart("insomnia_eye");
    public static final DeferredItem<Item> HOLLOW_RIB = bodyPart("hollow_rib");
    public static final DeferredItem<Item> PHANTOM_HEART = bodyPart("phantom_heart");
    // Spiders
    public static final DeferredItem<Item> SPIDER_GLAND = bodyPart("spider_gland");
    public static final DeferredItem<Item> TWISTED_FANG = bodyPart("twisted_fang");
    public static final DeferredItem<Item> CHITIN_PLATE = bodyPart("chitin_plate");
    public static final DeferredItem<Item> VENOM_FANG = bodyPart("venom_fang");
    // Enderman
    public static final DeferredItem<Item> NULL_RESIDUE = bodyPart("null_residue");
    public static final DeferredItem<Item> ENDER_MARROW = bodyPart("ender_marrow");
    public static final DeferredItem<Item> ECHOING_LENS = bodyPart("echoing_lens");
    // Goat
    public static final DeferredItem<Item> MOUNTAIN_TALLOW = bodyPart("mountain_tallow");
    public static final DeferredItem<Item> GOAT_FUR = bodyPart("goat_fur");
    public static final DeferredItem<Item> CLOVEN_HOOF = bodyPart("cloven_hoof");
    // Wolf
    public static final DeferredItem<Item> WOLF_FUR = bodyPart("wolf_fur");
    public static final DeferredItem<Item> SHARP_FANGS = bodyPart("sharp_fangs");
    public static final DeferredItem<Item> CANINE_TONGUE = bodyPart("canine_tongue");
    // Ghast
    public static final DeferredItem<Item> DRIED_TENDRIL = bodyPart("dried_tendril");
    public static final DeferredItem<Item> SHRIVELED_HEART = bodyPart("shriveled_heart");
    public static final DeferredItem<Item> CHARRED_EYE = bodyPart("charred_eye");
    // Villager
    public static final DeferredItem<Item> VILLAGER_HEART = bodyPart("villager_heart");
    public static final DeferredItem<Item> VILLAGER_NOSE = bodyPart("villager_nose");
    public static final DeferredItem<Item> VILLAGER_FLESH = bodyPart("villager_flesh");
    // Guardians
    public static final DeferredItem<Item> SPIKED_HEART = bodyPart("spiked_heart");
    public static final DeferredItem<Item> OILY_FLESH = bodyPart("oily_flesh");
    public static final DeferredItem<Item> GUARDIAN_EYE = bodyPart("guardian_eye");
    public static final DeferredItem<Item> ELDER_GUARDIAN_EYE = bodyPart("elder_guardian_eye");
    // Warden
    public static final DeferredItem<Item> DENSE_RIB = bodyPart("dense_rib");
    public static final DeferredItem<Item> RESONATING_ANTLER = bodyPart("resonating_antler");
    public static final DeferredItem<Item> BOOMING_DIAPHRAGM = bodyPart("booming_diaphragm");
    // Ravager and illagers
    public static final DeferredItem<Item> ILLAGER_NOSE = bodyPart("illager_nose");
    public static final DeferredItem<Item> TOUGH_FLESH = bodyPart("tough_flesh");
    public static final DeferredItem<Item> GIANT_TOOTH = bodyPart("giant_tooth");

    // Sanguine Leech
    public static final DeferredItem<Item> LEECH_TONGUE = bodyPart("leech_tongue");
    public static final DeferredItem<Item> BLOOD_SAC = bodyPart("blood_sac");
    public static final DeferredItem<Item> SQUIRMING_TAIL = bodyPart("squirming_tail");

    // Ender Dragon
    public static final DeferredItem<Item> DRACONIC_SCALES = bodyPart("draconic_scales");
    public static final DeferredItem<Item> BURNING_GLAND = bodyPart("burning_gland");
    public static final DeferredItem<Item> END_MEMBRANE = bodyPart("end_membrane");

    private ModItems() {
    }

    /** Body parts stack to 16. */
    private static DeferredItem<Item> bodyPart(String name) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(16)));
        BODY_PART_LIST.add(item);
        return item;
    }
}
