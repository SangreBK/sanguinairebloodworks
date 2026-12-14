package com.sanguinaire.conscript;

import com.sanguinaire.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

/**
 * A Conscript killed by an undead mob rises as one of them. It behaves like an ordinary zombie (burns in daylight,
 * hunts players and villagers, zombie damage), but never turns into a drowned.
 * <p>
 * Living Conscripts try to save it: a splash of Weakness, then a golden apple ({@link #startCuring}), after which it
 * shakes for 10 seconds and becomes a Conscript again, its old weapon back in hand, wearing its old look and with the
 * same Nullification Potions left on its belt (which shows them, like a living Conscript's).
 */
public class ZombifiedConscript extends Zombie {
    public static final int CURE_TICKS = 10 * 20;

    private static final EntityDataAccessor<Boolean> CURING =
            SynchedEntityData.defineId(ZombifiedConscript.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> POTIONS =
            SynchedEntityData.defineId(ZombifiedConscript.class, EntityDataSerializers.INT);
    /** The texture variant it had in life, restored if cured. */
    private int variant = -1;

    private int cureTicks;
    /** The weapon it carried in life; it fights bare-handed now, and gets it back if cured. */
    private ItemStack originalWeapon = ItemStack.EMPTY;

    public ZombifiedConscript(EntityType<? extends ZombifiedConscript> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CURING, false);
        builder.define(POTIONS, ConscriptEntity.MAX_POTIONS);
    }

    public void setConscriptState(int variant, int potions) {
        this.variant = variant;
        entityData.set(POTIONS, potions);
    }

    /** Nullification Potions still on its belt. */
    public int getPotions() {
        return entityData.get(POTIONS);
    }

    public void setOriginalWeapon(ItemStack weapon) {
        this.originalWeapon = weapon.copy();
    }

    public boolean isCuring() {
        return entityData.get(CURING);
    }

    /** The golden apple went down: shakes for 10 seconds, then is a Conscript again. Server only. */
    public void startCuring() {
        if (isCuring()) {
            return;
        }
        cureTicks = CURE_TICKS;
        entityData.set(CURING, true);
        removeEffect(MobEffects.WEAKNESS);
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, CURE_TICKS, 0));
        setTarget(null);
        playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && isCuring() && --cureTicks <= 0) {
            finishCuring((ServerLevel) level());
        }
    }

    private void finishCuring(ServerLevel level) {
        if (!EventHooks.canLivingConvert(this, ModEntities.CONSCRIPT.get(), timer -> cureTicks = timer)) {
            return;
        }
        ConscriptEntity conscript = convertTo(ModEntities.CONSCRIPT.get(), false);
        if (conscript == null) {
            return;
        }
        conscript.setItemSlot(EquipmentSlot.MAINHAND, originalWeapon.isEmpty() ? ConscriptEntity.createAxe(conscript.registryAccess()) : originalWeapon);
        conscript.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        conscript.setVariant(variant >= 0 ? variant : random.nextInt(ConscriptEntity.VARIANTS));
        conscript.setPotions(getPotions());
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, conscript.getX(), conscript.getEyeY(), conscript.getZ(), 8, 0.4D, 0.4D, 0.4D, 0.0D);
        level.levelEvent(null, 1027, conscript.blockPosition(), 0); // "zombie villager converted" sound
        EventHooks.onLivingConvert(this, conscript);
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSq) {
        return !isCuring() && super.removeWhenFarAway(distanceSq);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (!originalWeapon.isEmpty() && recentlyHit && source.getEntity() instanceof Player) {
            spawnAtLocation(originalWeapon.copy());
            originalWeapon = ItemStack.EMPTY;
        }
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CureTicks", isCuring() ? cureTicks : -1);
        tag.putInt("Variant", variant);
        tag.putInt("NullificationPotions", getPotions());
        if (!originalWeapon.isEmpty()) {
            tag.put("OriginalWeapon", originalWeapon.save(registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CureTicks") && tag.getInt("CureTicks") >= 0) {
            cureTicks = tag.getInt("CureTicks");
            entityData.set(CURING, true);
        }
        originalWeapon = tag.contains("OriginalWeapon") ? ItemStack.parseOptional(registryAccess(), tag.getCompound("OriginalWeapon")) : ItemStack.EMPTY;
        variant = tag.contains("Variant") ? tag.getInt("Variant") : -1;
        if (tag.contains("NullificationPotions")) {
            entityData.set(POTIONS, tag.getInt("NullificationPotions"));
        }
    }
}
