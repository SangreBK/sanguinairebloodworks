package com.sanguinaire.compat.skarrier;

import com.sanguinaire.Sanguinaire;
import com.sanguinaire.compat.CompatMods;
import com.sanguinaire.mutation.MutationTrait;
import com.sanguinaire.mutation.MutationType;
import com.sanguinaire.mutation.MutationAbilities;
import com.sanguinaire.mutation.TransformationManager;
import com.sanguinaire.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
 * <p>
 * <b>Wrought</b> shield (like the mob's shielding attack): a {@value #SHIELD_WINDUP_TICKS}-tick wind-up, then every
 * blow is turned aside until {@value #SHIELD_TOTAL_TICKS} ticks have passed; the player is slowed meanwhile.
 * <p>
 * <b>Voidrake</b> shot: one of the mob's own small ender blasts ({@code ender_blast_small_projectile}), fired
 * {@value #SHOT_DELAY_TICKS} ticks into the shooting animation. It is spawned clear of the player's hitbox, as it
 * detonates next to any living thing that isn't a Voidrake.
 * <p>
 * <b>Viruleon</b> sting (the mob's tail strike): after {@value #STING_DELAY_TICKS} ticks the stinger reaches
 * {@value #STING_RANGE} blocks ahead; everything it skewers takes {@value #STING_DAMAGE} damage once and is held
 * stunned for the rest of the strike ({@value #STING_HOLD_TICKS} ticks). Viruleon melee hits apply Venom (the mob's
 * own 10 seconds, level II) to creatures not already envenomed.
 * <p>
 * <b>Wrought</b> melee (its "strike"): handled by {@code GoatmanAttacks} like the Abomination's slam — the blow lands
 * {@value #WROUGHT_HIT_DELAY_TICKS} ticks into the {@value #WROUGHT_ATTACK_TICKS}-tick animation and no other attack is
 * possible until it ends; {@link #wroughtStrike} is the blow itself.
 * <p>
 * <b>Hellamander</b>: ignited for {@value #IGNITION_TICKS} ticks after touching fire or lava (the mob's
 * {@code ignites_hellamander} block tag) or being hit by fire. Melee hits apply Fire Hex to creatures without it, and
 * while ignited also set them alight. Flamethrower: the mob's {@code hellamander_fire_breath} projectiles after a
 * wind-up, hitting harder while ignited. The ignited look (the mob's lit texture) is sent to clients as an ability
 * animation.
 * <p>
 * Skarrier's Wrought, Voidrake, Viruleon and Hellamander animate with vanilla keyframe animations (public
 * {@code animationStateN} fields); the client side of that lives in {@code TransformationRenderer}.
 */
@Mod.EventBusSubscriber(modid = Sanguinaire.MOD_ID)
public final class SkarrierCompat {
    public static final String MOD = CompatMods.SKARRIER_MOBS;

    public static final RegistryObject<EntityType<?>> DRAGGER =
            RegistryObject.createOptional(id("dragger"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> DRAGGER_SILK =
            RegistryObject.createOptional(id("dragger_silk"), Registries.ITEM, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> WROUGHT =
            RegistryObject.createOptional(id("wrought"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> WROUGHT_SCALE =
            RegistryObject.createOptional(id("wrought_scale"), Registries.ITEM, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> VOIDRAKE =
            RegistryObject.createOptional(id("voidrake"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> VOID_SCALE =
            RegistryObject.createOptional(id("void_scale"), Registries.ITEM, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> VIRULEON =
            RegistryObject.createOptional(id("viruleon"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> VENOM_SACK =
            RegistryObject.createOptional(id("venom_sack"), Registries.ITEM, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> ENDER_BLAST_SMALL =
            RegistryObject.createOptional(id("ender_blast_small_projectile"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> HELLAMANDER =
            RegistryObject.createOptional(id("hellamander"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<Item> MAGMADERMIS =
            RegistryObject.createOptional(id("magmadermis"), Registries.ITEM, Sanguinaire.MOD_ID);
    public static final RegistryObject<EntityType<?>> HELLAMANDER_FIRE_BREATH =
            RegistryObject.createOptional(id("hellamander_fire_breath"), Registries.ENTITY_TYPE, Sanguinaire.MOD_ID);
    public static final RegistryObject<MobEffect> FIRE_HEX =
            RegistryObject.createOptional(id("fire_hex"), Registries.MOB_EFFECT, Sanguinaire.MOD_ID);
    public static final RegistryObject<MobEffect> QUAKE_VISUAL =
            RegistryObject.createOptional(id("quake_visual_effect"), Registries.MOB_EFFECT, Sanguinaire.MOD_ID);
    public static final RegistryObject<MobEffect> VENOM =
            RegistryObject.createOptional(id("venom"), Registries.MOB_EFFECT, Sanguinaire.MOD_ID);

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

    // Wrought shield: the mob winds up for 15 ticks and keeps its shield up until tick 100.
    public static final int SHIELD_WINDUP_TICKS = 15;
    public static final int SHIELD_TOTAL_TICKS = 100;
    /** Player → game time the shield was raised. */
    private static final Map<UUID, Long> SHIELDS = new HashMap<>();

    // Voidrake shot: the mob fires on tick 14 of its 20-tick shooting animation; the player fires sooner, with the
    // animation started part-way so the spit still lines up.
    public static final int SHOT_DELAY_TICKS = 7;
    public static final int SHOT_ANIMATION_OFFSET = 14 - SHOT_DELAY_TICKS;
    public static final int SHOT_ANIMATION_TICKS = 20 - SHOT_ANIMATION_OFFSET;
    private static final float SHOT_SPEED = 1.4F;
    /** The blast goes off within a block of any living thing, so it starts this far beyond the hitbox. */
    private static final double SHOT_CLEARANCE = 1.6D;
    /** Player → game time the shot leaves. */
    private static final Map<UUID, Long> SHOTS = new HashMap<>();

    // Viruleon sting: the mob's 4-second tail strike skewers from tick 40 to 73; the player's starts 30 ticks in.
    public static final int STING_ANIMATION_OFFSET = 30;
    public static final int STING_DELAY_TICKS = 40 - STING_ANIMATION_OFFSET;
    public static final int STING_HOLD_TICKS = 33;
    public static final int STING_ANIMATION_TICKS = 80 - STING_ANIMATION_OFFSET;
    public static final int STING_RANGE = 6;
    public static final float STING_DAMAGE = 8.0F;
    private static final Map<UUID, Sting> STINGS = new HashMap<>();
    /** Viruleon bites: Venom for 10 seconds at level II, as the mob's own attacks. */
    private static final int VENOM_TICKS = 200;
    private static final int VENOM_AMPLIFIER = 1;

    // Wrought strike: a 2.6 s animation; the blow lands on tick 35, 1.75 blocks ahead, reaching 2 blocks around.
    public static final int WROUGHT_ATTACK_TICKS = 52;
    public static final int WROUGHT_HIT_DELAY_TICKS = 35;
    private static final double STRIKE_DISTANCE = 1.75D;
    private static final double STRIKE_RADIUS = 2.0D;
    /** The mob's blow: its attack damage +7, or +3 into a raised shield (which it knocks out of use for 5 s). */
    private static final float STRIKE_BONUS = 7.0F;
    private static final float STRIKE_SHIELD_BONUS = 3.0F;
    private static final int STRIKE_SHIELD_DISABLE_TICKS = 100;

    // Hellamander.
    public static final int IGNITION_TICKS = 240;
    private static final TagKey<Block> IGNITES_HELLAMANDER = BlockTags.create(id("ignites_hellamander"));
    private static final int IGNITION_RESEND_TICKS = 20;
    private static final int FIRE_HEX_TICKS = 300;
    private static final int IGNITED_HIT_FIRE_SECONDS = 3;
    /** Player → game time the ignition ends; and when the last update about it went out. */
    private static final Map<UUID, Long> IGNITED_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> IGNITION_SENT_AT = new HashMap<>();
    // Flamethrower: the mob breathes from tick 52 to 108 of a 120-tick action; the player's wind-up is shorter, with
    // the 6-second animation entered part-way.
    public static final int BREATH_ANIMATION_OFFSET = 32;
    public static final int BREATH_START_TICKS = 52 - BREATH_ANIMATION_OFFSET;
    public static final int BREATH_END_TICKS = 108 - BREATH_ANIMATION_OFFSET;
    public static final int BREATH_ANIMATION_TICKS = 120 - BREATH_ANIMATION_OFFSET;
    private static final float BREATH_SPEED = 0.7F;
    private static final float BREATH_SPREAD = 3.0F;
    /** Each flame does 1 on impact and then the mob's 6 fire damage; while ignited, impacts hit this hard instead. */
    private static final float IGNITED_BREATH_DAMAGE = 9.0F;
    /** Player → game time the flamethrower started. */
    private static final Map<UUID, Long> BREATHS = new HashMap<>();

    private static final class Sting {
        final long startedAt;
        final Set<Integer> skewered = new HashSet<>();

        Sting(long startedAt) {
            this.startedAt = startedAt;
        }
    }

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
        tickShield(player);
        tickShot(player);
        tickSting(player);
        tickHellamander(player);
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
        UUID id = event.getEntity().getUUID();
        DRAGS.remove(id);
        SHIELDS.remove(id);
        SHOTS.remove(id);
        STINGS.remove(id);
        IGNITED_UNTIL.remove(id);
        IGNITION_SENT_AT.remove(id);
        BREATHS.remove(id);
    }

    // ---- Wrought strike -------------------------------------------------------------------------------------

    /**
     * The Wrought's blow (called by {@code GoatmanAttacks} when it lands): everything within reach in front takes the
     * player's attack damage +7 (+3 if it blocks with a shield, which is knocked out of use), is shaken and nudged
     * forward, with the mob's crunch, sweep sound and sweep particles.
     */
    public static void wroughtStrike(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z).normalize();
        Vec3 centre = player.position().add(0.0D, player.getBbHeight() * 0.4D, 0.0D)
                .add(flat.scale(player.getBbWidth() * 0.5D + STRIKE_DISTANCE));
        float attack = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hitSomething = false;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(STRIKE_RADIUS),
                entity -> entity != player && entity.isAlive() && !entity.isSpectator() && !player.isAlliedTo(entity)
                        && entity.getType() != WROUGHT.orElse(null))) {
            boolean shielded = victim.isBlocking();
            victim.hurt(player.damageSources().playerAttack(player), attack + (shielded ? STRIKE_SHIELD_BONUS : STRIKE_BONUS));
            victim.push(flat.x * 0.15D, 0.15D, flat.z * 0.15D);
            victim.hurtMarked = true;
            if (shielded && victim instanceof Player blocker) {
                blocker.getCooldowns().addCooldown(blocker.getUseItem().getItem(), STRIKE_SHIELD_DISABLE_TICKS);
                blocker.stopUsingItem();
                level.broadcastEntityEvent(blocker, (byte) 30); // shield break
                playSound(player, "item.shield.break", 1.4F, 0.55F);
            }
            if (QUAKE_VISUAL.isPresent()) {
                victim.addEffect(new MobEffectInstance(QUAKE_VISUAL.get(), 14, 8, false, false), player);
            }
            hitSomething = true;
        }
        if (hitSomething) {
            playSound(player, "block.nether_wart.break", 2.0F, 0.75F);
            playSound(player, "block.basalt.break", 2.0F, 0.5F);
        }
        for (int i = -1; i <= 1; i++) {
            Vec3 side = new Vec3(-flat.z, 0.0D, flat.x).scale(i * 1.2D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, centre.x + side.x, centre.y, centre.z + side.z, 1, 0.3D, 0.02D, 0.3D, 0.01D);
        }
        playSound(player, "entity.player.attack.sweep", 2.6F, 0.2F);
    }

    // ---- Hellamander ----------------------------------------------------------------------------------------

    public static boolean isIgnited(Player player) {
        Long until = IGNITED_UNTIL.get(player.getUUID());
        return until != null && player.level().getGameTime() < until;
    }

    private static void ignite(ServerPlayer player) {
        long now = player.level().getGameTime();
        boolean wasIgnited = isIgnited(player);
        IGNITED_UNTIL.put(player.getUUID(), now + IGNITION_TICKS);
        Long sent = IGNITION_SENT_AT.get(player.getUUID());
        if (!wasIgnited || sent == null || now - sent >= IGNITION_RESEND_TICKS) {
            IGNITION_SENT_AT.put(player.getUUID(), now);
            ModNetwork.playAbilityAnimation(player, MutationAbilities.ANIMATION_HELLAMANDER_IGNITED, IGNITION_TICKS);
        }
    }

    private static void tickHellamander(ServerPlayer player) {
        if (TransformationManager.getActive(player) != MutationType.HELLAMANDER) {
            if (IGNITED_UNTIL.remove(player.getUUID()) != null) {
                ModNetwork.playAbilityAnimation(player, MutationAbilities.ANIMATION_HELLAMANDER_IGNITED, 0);
            }
            BREATHS.remove(player.getUUID());
            return;
        }
        // Like the mob: fire or lava close by lights it up.
        BlockPos feet = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-2, -2, -2), feet.offset(1, 1, 1))) {
            if (player.level().getBlockState(pos).is(IGNITES_HELLAMANDER)) {
                ignite(player);
                break;
            }
        }
        Long started = BREATHS.get(player.getUUID());
        if (started == null) {
            return;
        }
        long elapsed = player.level().getGameTime() - started;
        if (elapsed >= BREATH_ANIMATION_TICKS) {
            BREATHS.remove(player.getUUID());
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 2, false, false, false));
        Vec3 look = player.getLookAngle();
        Vec3 mouth = player.getEyePosition().add(look.scale(player.getBbWidth() * 0.5D + 0.4D));
        if (elapsed < BREATH_START_TICKS) {
            // Wind-up: flames gather in the mouth.
            if (player.level() instanceof ServerLevel level && player.getRandom().nextFloat() < 0.8F) {
                level.sendParticles(searingFlame(), mouth.x, mouth.y, mouth.z, 1 + player.getRandom().nextInt(2), 0.2D, 0.2D, 0.2D, 0.03D);
            }
            return;
        }
        if (elapsed >= BREATH_END_TICKS || elapsed % 2 != 0 || !HELLAMANDER_FIRE_BREATH.isPresent()) {
            return;
        }
        int flames = 1 + player.getRandom().nextInt(3);
        for (int i = 0; i < flames; i++) {
            if (!(HELLAMANDER_FIRE_BREATH.get().create(player.level()) instanceof AbstractArrow flame)) {
                return;
            }
            flame.setOwner(player);
            flame.setBaseDamage(1.0D);
            flame.setKnockback(0);
            flame.setSilent(true);
            flame.setPierceLevel((byte) 20);
            flame.setPos(mouth.x, mouth.y - 0.1D, mouth.z);
            flame.shoot(look.x, look.y, look.z, BREATH_SPEED, BREATH_SPREAD);
            player.level().addFreshEntity(flame);
        }
        playSound(player, "entity.blaze.shoot", 0.5F, 0.3F);
    }

    public static void startBreath(ServerPlayer player) {
        BREATHS.put(player.getUUID(), player.level().getGameTime());
    }

    private static ParticleOptions searingFlame() {
        return ForgeRegistries.PARTICLE_TYPES.getValue(id("searing_flame")) instanceof ParticleOptions options
                ? options : ParticleTypes.FLAME;
    }

    /** Fire that a Hellamander shrugs off still lights it up (seen even when another handler cancels the damage). */
    @SubscribeEvent(receiveCanceled = true)
    public static void onFireHit(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().is(DamageTypeTags.IS_FIRE)
                && TransformationManager.getActive(player) == MutationType.HELLAMANDER) {
            ignite(player);
        }
    }

    /** Hellamander bites: Fire Hex on whatever lacks it (stronger while ignited), and while ignited they burn too. */
    @SubscribeEvent
    public static void onHellamanderHit(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (target.level().isClientSide()) {
            return;
        }
        // The flamethrower hits harder while ignited.
        Entity direct = source.getDirectEntity();
        if (direct != null && HELLAMANDER_FIRE_BREATH.isPresent() && direct.getType() == HELLAMANDER_FIRE_BREATH.get()
                && source.getEntity() instanceof Player owner && TransformationManager.getActive(owner) == MutationType.HELLAMANDER
                && isIgnited(owner)) {
            event.setAmount(Math.max(event.getAmount(), IGNITED_BREATH_DAMAGE));
            return;
        }
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof Player attacker) || direct != attacker
                || attacker == target || !TransformationManager.hasTrait(attacker, MutationTrait.FIRE_HEX_ON_HIT)) {
            return;
        }
        boolean ignited = isIgnited(attacker);
        if (FIRE_HEX.isPresent() && !target.hasEffect(FIRE_HEX.get())) {
            target.addEffect(new MobEffectInstance(FIRE_HEX.get(), FIRE_HEX_TICKS, ignited ? 1 : 0), attacker);
        }
        if (ignited) {
            target.setSecondsOnFire(IGNITED_HIT_FIRE_SECONDS);
        }
    }

    // ---- Wrought shield -------------------------------------------------------------------------------------

    public static void startShield(ServerPlayer player) {
        SHIELDS.put(player.getUUID(), player.level().getGameTime());
    }

    /** True once the shield is up (after the wind-up) and until it drops. */
    public static boolean isShielding(Player player) {
        Long since = SHIELDS.get(player.getUUID());
        if (since == null) {
            return false;
        }
        long elapsed = player.level().getGameTime() - since;
        return elapsed >= SHIELD_WINDUP_TICKS && elapsed < SHIELD_TOTAL_TICKS;
    }

    private static void tickShield(ServerPlayer player) {
        Long since = SHIELDS.get(player.getUUID());
        if (since == null) {
            return;
        }
        long elapsed = player.level().getGameTime() - since;
        if (elapsed >= SHIELD_TOTAL_TICKS || TransformationManager.getActive(player) != MutationType.WROUGHT) {
            SHIELDS.remove(player.getUUID());
            return;
        }
        // Planted behind the shield, like the mob (which slows itself the same way).
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 1, false, false, false));
        if (elapsed == SHIELD_WINDUP_TICKS) {
            playSound(player, "block.nether_wart.break", 1.8F, 1.5F);
            playSound(player, "block.basalt.break", 1.8F, 1.0F);
        }
    }

    /** A raised Wrought shield turns every blow aside (except damage nothing can stop, such as the void). */
    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isShielding(player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        event.setCanceled(true);
        playSound(player, "block.anvil.land", 0.5F, 0.6F);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY(0.6D), player.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.04D);
        }
    }

    // ---- Voidrake shot --------------------------------------------------------------------------------------

    public static void startShot(ServerPlayer player) {
        SHOTS.put(player.getUUID(), player.level().getGameTime() + SHOT_DELAY_TICKS);
    }

    private static void tickShot(ServerPlayer player) {
        Long fireAt = SHOTS.get(player.getUUID());
        if (fireAt == null || player.level().getGameTime() < fireAt) {
            return;
        }
        SHOTS.remove(player.getUUID());
        if (TransformationManager.getActive(player) != MutationType.VOIDRAKE || !ENDER_BLAST_SMALL.isPresent()
                || !(ENDER_BLAST_SMALL.get().create(player.level()) instanceof AbstractArrow blast)) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 from = player.getEyePosition().add(look.scale(player.getBbWidth() * 0.5D + SHOT_CLEARANCE));
        // As the mob's own shot: no arrow damage (the blast does the harm), no knockback, silent, piercing.
        blast.setOwner(player);
        blast.setBaseDamage(0.0D);
        blast.setKnockback(0);
        blast.setSilent(true);
        blast.setPierceLevel((byte) 1);
        blast.setPos(from.x, from.y - 0.1D, from.z);
        blast.shoot(look.x, look.y, look.z, SHOT_SPEED, 0.0F);
        player.level().addFreshEntity(blast);
        playSound(player, "entity.ender_dragon.shoot", 2.0F, 0.5F);
    }

    // ---- Viruleon sting -------------------------------------------------------------------------------------

    public static void startSting(ServerPlayer player) {
        STINGS.put(player.getUUID(), new Sting(player.level().getGameTime()));
    }

    private static void tickSting(ServerPlayer player) {
        Sting sting = STINGS.get(player.getUUID());
        if (sting == null) {
            return;
        }
        long elapsed = player.level().getGameTime() - sting.startedAt;
        if (elapsed >= STING_DELAY_TICKS + STING_HOLD_TICKS || TransformationManager.getActive(player) != MutationType.VIRULEON) {
            STINGS.remove(player.getUUID());
            return;
        }
        // Braced for the strike, like the mob.
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 3, false, false, false));
        if (elapsed < STING_DELAY_TICKS) {
            return;
        }
        if (elapsed == STING_DELAY_TICKS) {
            playSound(player, "block.nether_wart.break", 0.75F, 1.0F);
            playSound(player, "entity.evoker_fangs.attack", 0.75F, 1.0F);
        }
        Vec3 look = player.getLookAngle();
        Vec3 origin = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        Set<LivingEntity> reached = new HashSet<>();
        for (int step = 1; step <= STING_RANGE; step++) {
            Vec3 point = origin.add(look.scale(step));
            reached.addAll(player.level().getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(1.0D),
                    entity -> entity != player && entity.isAlive() && !entity.isSpectator()));
        }
        for (LivingEntity victim : reached) {
            if (sting.skewered.add(victim.getId())) {
                victim.hurt(player.damageSources().mobAttack(player), STING_DAMAGE);
            }
        }
        // Everything on the stinger stays pinned (the mob's Slowness X) until the strike ends.
        for (int id : sting.skewered) {
            if (player.level().getEntity(id) instanceof LivingEntity victim && victim.isAlive()) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 9, false, true, true), player);
                victim.setDeltaMovement(0.0D, Math.min(victim.getDeltaMovement().y, 0.0D), 0.0D);
                victim.hurtMarked = true;
            }
        }
    }

    /** Viruleon bites envenom whatever isn't envenomed already. */
    @SubscribeEvent
    public static void onMeleeHit(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || !VENOM.isPresent() || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !(event.getSource().getEntity() instanceof Player attacker) || event.getSource().getDirectEntity() != attacker
                || attacker == target || !TransformationManager.hasTrait(attacker, MutationTrait.VENOM_ON_HIT)
                || target.hasEffect(VENOM.get())) {
            return;
        }
        target.addEffect(new MobEffectInstance(VENOM.get(), VENOM_TICKS, VENOM_AMPLIFIER), attacker);
    }

    private static void playSound(ServerPlayer player, String soundId, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundId));
        if (sound != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
        }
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
