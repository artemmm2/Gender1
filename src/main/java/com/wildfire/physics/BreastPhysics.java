package com.wildfire.physics;

import com.wildfire.api.IGenderArmor;
import com.wildfire.main.GenderPlayer;
import com.wildfire.main.WildfireHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class BreastPhysics {

	private float bounceVel = 0, targetBounce = 0, velocity = 0, wfg_femaleBreast, wfg_preBounce;
	private float bounceRotVel = 0, targetRotVel = 0, rotVelocity = 0, wfg_bounceRotation, wfg_preBounceRotation;
	private float bounceVelX = 0, targetBounceX = 0, velocityX = 0, wfg_femaleBreastX, wfg_preBounceX;

	private boolean justSneaking = false, alreadySleeping = false;
	private float breastSize = 0, preBreastSize = 0;

	private Vec3d motion;
	private Vec3d prePos;
	private final GenderPlayer genderPlayer;

	public BreastPhysics(GenderPlayer genderPlayer) {
		this.genderPlayer = genderPlayer;
	}

	private int randomB = 1;
	private boolean alreadyFalling = false;

	public void update(PlayerEntity plr, IGenderArmor armor) {
		this.wfg_preBounce = this.wfg_femaleBreast;
		this.wfg_preBounceX = this.wfg_femaleBreastX;
		this.wfg_preBounceRotation = this.wfg_bounceRotation;
		this.preBreastSize = this.breastSize;

		if(this.prePos == null) {
			this.prePos = plr.getPos();
			return;
		}

		float breastWeight = genderPlayer.getBustSize() * 1.25f;
		float targetBreastSize = genderPlayer.getBustSize();

		if (!genderPlayer.getGender().canHaveBreasts()) {
			targetBreastSize = 0;
		} else {
			float tightness = MathHelper.clamp(armor.tightness(), 0, 1);
			targetBreastSize *= 1 - 0.15F * tightness;
		}

		if(breastSize < targetBreastSize) {
			breastSize += Math.abs(breastSize - targetBreastSize) / 2f;
		} else {
			breastSize -= Math.abs(breastSize - targetBreastSize) / 2f;
		}

		this.motion = plr.getPos().subtract(this.prePos);
		this.prePos = plr.getPos();

		float bounceIntensity = (targetBreastSize * 3f) * genderPlayer.getBounceMultiplier();
		float resistance = MathHelper.clamp(armor.physicsResistance(), 0, 1);
		bounceIntensity *= 1 - resistance;

		if(!genderPlayer.getBreasts().isUniboob()) {
			bounceIntensity = bounceIntensity * WildfireHelper.randFloat(0.5f, 1.5f);
		}
		if(plr.fallDistance > 0 && !alreadyFalling) {
			randomB = plr.getWorld().random.nextBoolean() ? -1 : 1;
			alreadyFalling = true;
		}
		if(plr.fallDistance == 0) alreadyFalling = false;

		this.targetBounce = (float) motion.y * bounceIntensity;
		this.targetBounce += breastWeight;
		this.targetRotVel = -((plr.bodyYaw - plr.prevBodyYaw) / 15f) * bounceIntensity;

		float f = 1.0F;
		f = (float) plr.getVelocity().lengthSquared();
		f = f / 0.2F;
		f = f * f * f;
		if (f < 1.0F) f = 1.0F;

		this.targetBounce += MathHelper.cos(plr.limbAngle * 0.6662F + (float)Math.PI) * 0.5F * plr.limbDistance * 0.5F / f;
		this.targetRotVel += (float) motion.y * bounceIntensity * randomB;

		if(plr.getPose() == EntityPose.CROUCHING && !this.justSneaking) {
			this.justSneaking = true;
			this.targetBounce += bounceIntensity;
		}
		if(plr.getPose() != EntityPose.CROUCHING && this.justSneaking) {
			this.justSneaking = false;
			this.targetBounce += bounceIntensity;
		}

		if(plr.getVehicle() != null) {
			if(plr.getVehicle() instanceof BoatEntity boat) {
				int rowTime = (int) boat.interpolatePaddlePhase(0, plr.limbAngle);
				int rowTime2 = (int) boat.interpolatePaddlePhase(1, plr.limbAngle);
				float rotationL = (float) MathHelper.clampedLerp(-(float)Math.PI / 3F, -0.2617994F, (double) ((MathHelper.sin(-rowTime2) + 1.0F) / 2.0F));
				float rotationR = (float) MathHelper.clampedLerp(-(float)Math.PI / 4F, (float)Math.PI / 4F, (double) ((MathHelper.sin(-rowTime + 1.0F) + 1.0F) / 2.0F));
				if(rotationL < -1 || rotationR < -0.6f) {
					this.targetBounce = bounceIntensity / 3.25f;
				}
			}
			if(plr.getVehicle() instanceof MinecartEntity cart) {
				float speed = (float) cart.getVelocity().lengthSquared();
				if(Math.random() * speed < 0.5f && speed > 0.2f) {
					if(Math.random() > 0.5) this.targetBounce = -bounceIntensity / 6f;
					else this.targetBounce = bounceIntensity / 6f;
				}
			}
			if(plr.getVehicle() instanceof HorseBaseEntity horse) {
				float movement = (float) horse.getVelocity().lengthSquared();
				if(horse.age % clampMovement(movement) == 5 && movement > 0.1f) this.targetBounce = bounceIntensity / 4f;
			}
			if(plr.getVehicle() instanceof PigEntity pig) {
				float movement = (float) pig.getVelocity().lengthSquared();
				if(pig.age % clampMovement(movement) == 5 && movement > 0.08f) this.targetBounce = bounceIntensity / 4f;
			}
			if(plr.getVehicle() instanceof StriderEntity strider) {
				this.targetBounce += ((float) (strider.getMountedHeightOffset()*3f) - 4.5f) * bounceIntensity;
			}
		}
		if(plr.handSwinging && plr.age % 5 == 0 && plr.getPose() != EntityPose.SLEEPING) {
			if(Math.random() > 0.5) this.targetBounce += -0.25f * bounceIntensity;
			else this.targetBounce += 0.25f * bounceIntensity;
		}
		if(plr.getPose() == EntityPose.SLEEPING && !this.alreadySleeping) {
			this.targetBounce = bounceIntensity;
			this.alreadySleeping = true;
		}
		if(plr.getPose() != EntityPose.SLEEPING && this.alreadySleeping) {
			this.targetBounce = bounceIntensity;
			this.alreadySleeping = false;
		}

		float percent = genderPlayer.getFloppiness();
		float bounceAmount = MathHelper.clamp(0.45f * (1f - percent) + 0.15f, 0.15f, 0.6f);
		float delta = 2.25f - bounceAmount;

		if(bounceVel < -0.5f) targetBounce += Math.abs(bounceVel + 0.5f) * 0.5f;
		if(bounceVel > 2.5f) targetBounce -= Math.abs(bounceVel - 2.65f) * 0.5f;

		targetBounce = MathHelper.clamp(targetBounce, -1.5f, 2.5f);
		targetRotVel = MathHelper.clamp(targetRotVel, -25f, 25f);

		this.velocity = MathHelper.lerp(bounceAmount, this.velocity, (this.targetBounce - this.bounceVel) * delta);
		this.bounceVel += this.velocity * percent * 1.1625f;

		this.velocityX = MathHelper.lerp(bounceAmount, this.velocityX, (this.targetBounceX - this.bounceVelX) * delta);
		this.bounceVelX += this.velocityX * percent;

		this.rotVelocity = MathHelper.lerp(bounceAmount, this.rotVelocity, (this.targetRotVel - this.bounceRotVel) * delta);
		this.bounceRotVel += this.rotVelocity * percent;

		this.wfg_bounceRotation = this.bounceRotVel;
		this.wfg_femaleBreastX = this.bounceVelX;
		this.wfg_femaleBreast = this.bounceVel;
	}

	public float getBreastSize(float partialTicks) {
		return MathHelper.lerp(partialTicks, preBreastSize, breastSize);
	}

	public float getPreBounceY() { return this.wfg_preBounce; }
	public float getBounceY() { return this.wfg_femaleBreast; }
	public float getPreBounceX() { return this.wfg_preBounceX; }
	public float getBounceX() { return this.wfg_femaleBreastX; }
	public float getBounceRotation() { return this.wfg_bounceRotation; }
	public float getPreBounceRotation() { return this.wfg_preBounceRotation; }

	private int clampMovement(float movement) {
		int val = (int) (10 - movement*2f);
		return Math.max(val, 1);
	}
}