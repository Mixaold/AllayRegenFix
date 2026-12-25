package net.allayregenfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
//? if >=1.20 {
import net.minecraft.world.damagesource.DamageTypes;
//? }
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.Level;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? } else {
/*import net.minecraft.nbt.CompoundTag;*/
//? }
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes MC-278599 / MC-274139:
 * <p>
 * In vanilla, campfire damage (1.0 HP / 10 ticks = 2.0 HP/s), drowning damage (2.0 HP / 20 ticks = 2.0 HP/s),
 * and Allay passive regeneration (1.0 HP / 10 ticks = 2.0 HP/s) have identical rates (zero safety margin).
 * Because {@code Entity.tickCount} and the hurt i-frame cooldown ({@code invulnerableTime} / {@code damageCooldownTime})
 * + {@code lastHurt} are not persisted to NBT while {@code Health} and {@code Air} are, every chunk unload/reload
 * resets the regen countdown to 10 ticks and lets campfires deal an immediate unmitigated hit on tick 1.
 * Lost HP can never be recovered while standing on a campfire or drowning, so repeated chunk unloads drain the Allay to 0 HP.
 */
@Mixin(Allay.class)
public abstract class AllayMixin extends PathfinderMob {
	@Unique
	private static final int ALLAY_REGEN_INTERVAL_TICKS = 10;

	@Unique
	private static final int MAX_DAMAGE_COOLDOWN_TICKS = 20;

	@Unique
	private static final int NON_AMBIENT_RECOVERY_DELAY_TICKS = 60;

	@Unique
	private static final float AMBIENT_RECOVERY_BONUS_HP = 0.25F;

	@Unique
	private static final String NBT_REGEN_TICKS = "allay_regen_fix:regen_ticks";

	@Unique
	private static final String NBT_DAMAGE_COOLDOWN = "allay_regen_fix:damage_cooldown";

	@Unique
	private static final String NBT_LAST_HURT = "allay_regen_fix:last_hurt";

	@Unique
	private int allayRegenFix$regenTicks;

	@Unique
	private int allayRegenFix$nonAmbientCooldown;

	protected AllayMixin(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	@Redirect(
		method = "aiStep",
		at = @At(
			value = "INVOKE",
			//? if >=26.4 {
			/*target = "Lnet/minecraft/world/entity/animal/allay/Allay;healNaturally(F)V"*/
			//? } else {
			target = "Lnet/minecraft/world/entity/animal/allay/Allay;heal(F)V"
			//? }
		)
	)
	private void allayRegenFix$suppressVanillaRegen(Allay instance, float amount) {
		// Handled by allayRegenFix$tickPersistedRegen using a persisted tick counter instead of Entity.tickCount.
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void allayRegenFix$tickPersistedRegen(CallbackInfo ci) {
		//? if >=1.20 {
		if (!(this.level() instanceof ServerLevel) || !this.isAlive()) {
		//? } else {
		/*if (!(this.level instanceof ServerLevel) || !this.isAlive()) {*/
		//? }
			return;
		}

		DamageSource lastSource = this.getLastDamageSource();
		boolean ambientCampfireOrDrown = false;
		if (lastSource != null) {
			//? if >=1.21 {
			boolean regularCampfire = lastSource.is(DamageTypes.CAMPFIRE) && this.lastHurt <= 1.0F;
			boolean drowning = lastSource.is(DamageTypes.DROWN) && this.lastHurt <= 2.0F;
			//? } else if >=1.20 {
			/*boolean regularCampfire = lastSource.is(DamageTypes.IN_FIRE) && this.lastHurt <= 1.0F;
			boolean drowning = lastSource.is(DamageTypes.DROWN) && this.lastHurt <= 2.0F;*/
			//? } else {
			/*boolean regularCampfire = lastSource == DamageSource.IN_FIRE && this.lastHurt <= 1.0F;
			boolean drowning = lastSource == DamageSource.DROWN && this.lastHurt <= 2.0F;*/
			//? }
			if (regularCampfire || drowning) {
				ambientCampfireOrDrown = true;
			} else {
				// Any non-ambient hazard (combat, soul campfire 2.0F, lava, cramming 6.0F, arrows, etc.)
				// keeps regeneration strictly at vanilla 1.0 HP / 10 ticks (2.0 HP/s).
				this.allayRegenFix$nonAmbientCooldown = NON_AMBIENT_RECOVERY_DELAY_TICKS;
			}
		}

		if (this.allayRegenFix$nonAmbientCooldown > 0) {
			this.allayRegenFix$nonAmbientCooldown--;
		}

		this.allayRegenFix$regenTicks++;
		if (this.allayRegenFix$regenTicks >= ALLAY_REGEN_INTERVAL_TICKS) {
			this.allayRegenFix$regenTicks = 0;
			float healAmount = 1.0F;
			// Only when damaged and peacefully taking regular campfire (1.0F) or drowning (2.0F) ticks
			// with no other damage source for 3+ seconds, add a gentle +0.25 HP recovery margin so
			// pre-existing damage or brief silverfish cramming spikes can slowly heal back to full HP.
			if (ambientCampfireOrDrown
				&& this.allayRegenFix$nonAmbientCooldown == 0
				&& this.getHealth() < this.getMaxHealth()) {
				healAmount = 1.0F + AMBIENT_RECOVERY_BONUS_HP;
			}
			//? if >=26.4 {
			/*this.healNaturally(healAmount);*/
			//? } else {
			this.heal(healAmount);
			//? }
		}
	}

	@Unique
	private int allayRegenFix$getDamageCooldown() {
		//? if >=26.3 {
		return this.damageCooldownTime;
		//? } else {
		/*return this.invulnerableTime;*/
		//? }
	}

	@Unique
	private void allayRegenFix$setDamageCooldown(int ticks) {
		//? if >=26.3 {
		this.damageCooldownTime = ticks;
		//? } else {
		/*this.invulnerableTime = ticks;*/
		//? }
	}

	//? if >=1.21.6 {
	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$saveState(ValueOutput output, CallbackInfo ci) {
		output.putInt(NBT_REGEN_TICKS, this.allayRegenFix$regenTicks);
		int cooldown = this.allayRegenFix$getDamageCooldown();
		if (cooldown > 0) {
			output.putInt(NBT_DAMAGE_COOLDOWN, cooldown);
			if (this.lastHurt > 0.0F) {
				output.putFloat(NBT_LAST_HURT, this.lastHurt);
			}
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$loadState(ValueInput input, CallbackInfo ci) {
		var savedRegen = input.getInt(NBT_REGEN_TICKS);
		if (savedRegen.isPresent()) {
			this.allayRegenFix$regenTicks = Math.max(0, Math.min(savedRegen.get(), ALLAY_REGEN_INTERVAL_TICKS - 1));
		} else if (this.getHealth() < this.getMaxHealth()) {
			// Pre-mod damaged Allay: trigger heal on the first tick after load instead of waiting 10 ticks.
			this.allayRegenFix$regenTicks = ALLAY_REGEN_INTERVAL_TICKS - 1;
		}

		var savedCooldown = input.getInt(NBT_DAMAGE_COOLDOWN);
		if (savedCooldown.isPresent()) {
			this.allayRegenFix$setDamageCooldown(Math.max(0, Math.min(savedCooldown.get(), MAX_DAMAGE_COOLDOWN_TICKS)));
			float savedLastHurt = input.getFloatOr(NBT_LAST_HURT, 0.0F);
			if (savedLastHurt > 0.0F) {
				this.lastHurt = savedLastHurt;
			}
		} else if (this.hurtTime > 0 && this.allayRegenFix$getDamageCooldown() <= 0) {
			// Pre-mod Allay saved mid-damage-flash: reconstruct remaining i-frames from vanilla HurtTime.
			this.allayRegenFix$setDamageCooldown(10 + Math.min(this.hurtTime, 10));
			if (this.lastHurt <= 0.0F) {
				this.lastHurt = 1.0F;
			}
		}
	}
	//? } else if >=1.21.5 {
	/*@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$saveState(CompoundTag tag, CallbackInfo ci) {
		tag.putInt(NBT_REGEN_TICKS, this.allayRegenFix$regenTicks);
		int cooldown = this.allayRegenFix$getDamageCooldown();
		if (cooldown > 0) {
			tag.putInt(NBT_DAMAGE_COOLDOWN, cooldown);
			if (this.lastHurt > 0.0F) {
				tag.putFloat(NBT_LAST_HURT, this.lastHurt);
			}
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$loadState(CompoundTag tag, CallbackInfo ci) {
		var savedRegen = tag.getInt(NBT_REGEN_TICKS);
		if (savedRegen.isPresent()) {
			this.allayRegenFix$regenTicks = Math.max(0, Math.min(savedRegen.get(), ALLAY_REGEN_INTERVAL_TICKS - 1));
		} else if (this.getHealth() < this.getMaxHealth()) {
			this.allayRegenFix$regenTicks = ALLAY_REGEN_INTERVAL_TICKS - 1;
		}

		var savedCooldown = tag.getInt(NBT_DAMAGE_COOLDOWN);
		if (savedCooldown.isPresent()) {
			this.allayRegenFix$setDamageCooldown(Math.max(0, Math.min(savedCooldown.get(), MAX_DAMAGE_COOLDOWN_TICKS)));
			float savedLastHurt = tag.getFloatOr(NBT_LAST_HURT, 0.0F);
			if (savedLastHurt > 0.0F) {
				this.lastHurt = savedLastHurt;
			}
		} else if (this.hurtTime > 0 && this.allayRegenFix$getDamageCooldown() <= 0) {
			this.allayRegenFix$setDamageCooldown(10 + Math.min(this.hurtTime, 10));
			if (this.lastHurt <= 0.0F) {
				this.lastHurt = 1.0F;
			}
		}
	}*/
	//? } else {
	/*@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$saveState(CompoundTag tag, CallbackInfo ci) {
		tag.putInt(NBT_REGEN_TICKS, this.allayRegenFix$regenTicks);
		int cooldown = this.allayRegenFix$getDamageCooldown();
		if (cooldown > 0) {
			tag.putInt(NBT_DAMAGE_COOLDOWN, cooldown);
			if (this.lastHurt > 0.0F) {
				tag.putFloat(NBT_LAST_HURT, this.lastHurt);
			}
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void allayRegenFix$loadState(CompoundTag tag, CallbackInfo ci) {
		if (tag.contains(NBT_REGEN_TICKS)) {
			this.allayRegenFix$regenTicks = Math.max(0, Math.min(tag.getInt(NBT_REGEN_TICKS), ALLAY_REGEN_INTERVAL_TICKS - 1));
		} else if (this.getHealth() < this.getMaxHealth()) {
			this.allayRegenFix$regenTicks = ALLAY_REGEN_INTERVAL_TICKS - 1;
		}

		if (tag.contains(NBT_DAMAGE_COOLDOWN)) {
			this.allayRegenFix$setDamageCooldown(Math.max(0, Math.min(tag.getInt(NBT_DAMAGE_COOLDOWN), MAX_DAMAGE_COOLDOWN_TICKS)));
			if (tag.contains(NBT_LAST_HURT)) {
				float savedLastHurt = tag.getFloat(NBT_LAST_HURT);
				if (savedLastHurt > 0.0F) {
					this.lastHurt = savedLastHurt;
				}
			}
		} else if (this.hurtTime > 0 && this.allayRegenFix$getDamageCooldown() <= 0) {
			this.allayRegenFix$setDamageCooldown(10 + Math.min(this.hurtTime, 10));
			if (this.lastHurt <= 0.0F) {
				this.lastHurt = 1.0F;
			}
		}
	}*/
	//? }
}
