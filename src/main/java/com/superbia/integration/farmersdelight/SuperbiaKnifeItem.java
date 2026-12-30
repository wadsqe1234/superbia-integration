package com.superbia.integration.farmersdelight;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.tag.ModTags;

/**
 * Farmer's Delight knife with two additions:
 * <ul>
 *   <li>instant breaking of every block in {@code farmersdelight:mineable/knife} (speed 4096, always the
 *       correct tool, mirroring the core Superbia tools);</li>
 *   <li>one extra {@code Float.MAX_VALUE} damage hit from {@code superbia_integration:reality_collapse}
 *       applied only inside {@link #hurtEnemy}, which vanilla calls only after the target's own
 *       {@code hurt(...)} for the normal attack returned {@code true}. Blocked (shield), invulnerable,
 *       dead or otherwise not-hurt targets therefore never receive this extra strike. It is a plain
 *       damage call, not the core ForceKill chain, so normal death handling (totems, death events) applies.</li>
 *   <li>enchanting table enabled (isEnchantable is intentionally not overridden), enchantability 30,
 *       and the enchantment glint is disabled ({@link #isFoil} returns false).</li>
 * </ul>
 */
public class SuperbiaKnifeItem extends KnifeItem {
    private static final float INSTANT_SPEED = 4096.0F;
    private static final int ENCHANTMENT_VALUE = 30;

    public SuperbiaKnifeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    /** Enchanting-table power for the Blade of Reality Collapse (tier value would be 15). */
    @Override
    public int getEnchantmentValue() {
        return ENCHANTMENT_VALUE;
    }

    /** No enchantment glint regardless of stored enchantments; the blade stays enchantable at the table. */
    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(ModTags.Blocks.MINEABLE_WITH_KNIFE)) {
            return INSTANT_SPEED;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (state.is(ModTags.Blocks.MINEABLE_WITH_KNIFE)) {
            return true;
        }
        return super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !target.level().isClientSide()) {
            target.hurt(RealityCollapseDamage.source(player), Float.MAX_VALUE);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
