package com.sidebyside.mixin;

import com.sidebyside.player.AttackCharge;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements AttackCharge {
    @Shadow
    protected int attackStrengthTicker;

    @Override
    public void sidebyside$setAttackStrengthTicker(int ticks) {
        this.attackStrengthTicker = ticks;
    }

    @Override
    public int sidebyside$getAttackStrengthTicker() {
        return this.attackStrengthTicker;
    }
}
