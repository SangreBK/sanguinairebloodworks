package com.sanguinaire.compat.skarrier;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.compat.CompatMods;
import com.sanguinaire.mutation.MutationType;
import com.sanguinaire.mutation.TransformationManager;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Skarrier Mobs integration (optional; see {@link CompatMods}). Everything of Skarrier's is referenced by id, so this
 * class loads and runs fine without his mod (the serums using it are simply unavailable then).
 * <p>
 * <b>Adding another Skarrier creature:</b> add its entity / drop ids here, a {@link MutationType} constant with
 * {@code CompatMods.SKARRIER_MOBS} as its mod (stats come from the mob's own attributes automatically), its cases in
 * the {@code MutationType} switches (traits, appearance, sounds), optional drop items in the {@code body_parts} tag
 * (with {@code "required": false}), and lang keys. The journal category and creative-tab order follow on their own.
 * <p>
 * <b>Dragger</b> web (active ability, mirroring the mob's own drag attack): the creature under your crosshair within
 * {@value #DRAG_RANGE} blocks is caught by a strand of web and hauled towards you for {@value #DRAG_TICKS} ticks, a tug
 * every {@value #TUG_INTERVAL} ticks, with Skarrier's web particles and damage type. The strand snaps if the victim
 * dies or gets {@value #SNAP_RANGE} blocks away, or the player stops being a Dragger.
 */
@Mod.EventBusSubscriber(modid = Sanguinaire.MOD_ID)
public final class SkarrierCompat {
    public static final String MOD = CompatMods.SKARRIER_MOBS;

    public static final RegistryObject<EntityType<?>> DRAGGER =
            RegistryObject.createOptional(id("dragger"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> DRAGGER_SILK =
            RegistryObject.createOptional(id("dragger_silk"), Registries.ITEM, Sanguinaire.MOD_ID);

    private static final ResourceLocation WEB_PARTICLE = id("dragger_web_particle");
    private static final ResourceKey<DamageType> WEB_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, id("dragger_web"));

    public static final double DRAG_RANGE = 10.0D;
    public static final int DRAG_TICKS = 100;
    private static final int TUG_INTERVAL = 10;
    private static final double SNAP_RANGE = 16.0D;
    /** The mob's tug speeds are 1.8 and 2.6; the pull scales with distance between those so no one is flung past you. */
    private static final double MIN_TUG = 0.6D;
    private static final double MAX_TUG = 2.6D;

    private static final Map<UUID, Drag> DRAGS = new HashMap<>();

    private record Drag(int targetId, long endsAt) {
    }

    private SkarrierCompat() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD, path);
    }

    public static boolean isLoaded() {
        return CompatMods.isLoaded(MOD);
    }

    /** Starts the Dragger web on {@code target}. */
    public static void startDrag(ServerPlayer player, LivingEntity target) {
        DRAGS.put(player.getUUID(), new Drag(target.getId(), player.level().getGameTime() + DRAG_TICKS));
        tug(player, target);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Drag drag = DRAGS.get(player.getUUID());
        if (drag == null) {
            return;
        }
        long now = player.level().getGameTime();
        Entity entity = player.level().getEntity(drag.targetId());
        if (now >= drag.endsAt() || !(entity instanceof LivingEntity target) || !target.isAlive()
                || target.distanceTo(player) > SNAP_RANGE || TransformationManager.getActive(player) != MutationType.DRAGGER) {
            DRAGS.remove(player.getUUID());
            return;
        }
        if ((drag.endsAt() - now) % TUG_INTERVAL == 0) {
            tug(player, target);
        }
        if (player.tickCount % 2 == 0) {
            strand(player, target);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        DRAGS.remove(event.getEntity().getUUID());
    }

    /** One haul towards the player (like the mob: a sharp horizontal yank with a little lift), plus the web's sting. */
    private static void tug(ServerPlayer player, LivingEntity target) {
        Vec3 towards = new Vec3(player.getX() - target.getX(), 0.0D, player.getZ() - target.getZ());
        double distance = towards.length();
        if (distance > 1.0E-3D) {
            double strength = Mth.clamp(distance * 0.35D, MIN_TUG, MAX_TUG);
            Vec3 pull = towards.scale(strength / distance);
            target.setDeltaMovement(pull.x, 0.3D, pull.z);
            target.hurtMarked = true;
        }
        target.hurt(webDamage(player), 0.01F); // the mob's own token sting: credits the attack to the Dragger
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.2F, 1.8F);
        strand(player, target);
    }

    /** Web particles along the strand between the two. */
    private static void strand(ServerPlayer player, LivingEntity target) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        ParticleOptions particle = webParticle();
        Vec3 from = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        int steps = Math.max(2, (int) (from.distanceTo(to) * 2.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.lerp(to, i / (double) steps);
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static ParticleOptions webParticle() {
        return ForgeRegistries.PARTICLE_TYPES.getValue(WEB_PARTICLE) instanceof ParticleOptions options
                ? options : new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.COBWEB));
    }

    private static DamageSource webDamage(ServerPlayer player) {
        Optional<Holder.Reference<DamageType>> type = player.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE).getHolder(WEB_DAMAGE);
        return type.<DamageSource>map(holder -> new DamageSource(holder, player))
                .orElseGet(() -> player.damageSources().playerAttack(player));
    }
}
