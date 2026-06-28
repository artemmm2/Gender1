package com.wildfire.mixins;

import com.mojang.authlib.GameProfile;
import com.wildfire.api.IGenderArmor;
import com.wildfire.main.GenderPlayer;
import com.wildfire.main.WildfireGender;
import com.wildfire.main.WildfireHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = PlayerEntity.class, priority = 900)
public abstract class PlayerEntityMixin extends LivingEntity {

    public float wfg_femaleBreast;
    public float wfg_preBounce;

    float bounceVel = 0;
    float targetBounce = 0;
    float preY = 0;

    boolean justSneaking = false;
    boolean alreadySleeping = false;

    // Конструктор остается для соответствия абстрактному классу LivingEntity
    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(at = @At("TAIL"), method = "tick")
    public void onTick(CallbackInfo info) {
        this.tickWildfire();
    }

    public void tickWildfire() {
        // Используем getWorld() вместо прямого доступа к world
        if (this.getWorld().isClient) {
            GenderPlayer aPlr = WildfireGender.getPlayerById(this.getUuid());
            if (aPlr == null) return;

            PlayerEntity plr = (PlayerEntity) (Object) this;
            IGenderArmor armor = WildfireHelper.getArmorConfig(plr.getEquippedStack(EquipmentSlot.CHEST));

            aPlr.getLeftBreastPhysics().update(plr, armor);
            aPlr.getRightBreastPhysics().update(plr, armor);
        }
    }
}