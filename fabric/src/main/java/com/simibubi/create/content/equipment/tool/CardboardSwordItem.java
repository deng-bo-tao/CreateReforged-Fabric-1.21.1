package com.simibubi.create.content.equipment.tool;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSoundEvents;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class CardboardSwordItem extends SwordItem {

	public CardboardSwordItem(Properties pProperties) {
		super(AllToolMaterials.CARDBOARD, pProperties);
	}

	public static void register() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			ItemStack itemStack = player.getItemInHand(hand);
			if (!AllItems.CARDBOARD_SWORD.isIn(itemStack))
				return InteractionResult.PASS;
			if (level.isClientSide())
				AllSoundEvents.CARDBOARD_SWORD.playAt(level, pos, 0.5f, 1.85f, false);
			else
				AllSoundEvents.CARDBOARD_SWORD.play(level, player, pos, 0.5f, 1.85f);
			return InteractionResult.PASS;
		});

		AttackEntityCallback.EVENT.register((attacker, level, hand, target, hitResult) -> {
			if (level.isClientSide())
				return InteractionResult.PASS;
			if (!(target instanceof LivingEntity livingTarget) || livingTarget.getType().is(EntityTypeTags.ARTHROPOD))
				return InteractionResult.PASS;
			ItemStack stack = attacker.getItemInHand(InteractionHand.MAIN_HAND);
			if (!(AllItems.CARDBOARD_SWORD.isIn(stack)))
				return InteractionResult.PASS;

			AllSoundEvents.CARDBOARD_SWORD.playFrom(attacker, 0.75f, 1.85f);

			float knockbackStrength = (float) (attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK) + 2);
			if (attacker.level() instanceof ServerLevel serverLevel)
				knockbackStrength = EnchantmentHelper.modifyKnockback(serverLevel, stack, livingTarget, serverLevel.damageSources().playerAttack(attacker), knockbackStrength);
			if (attacker.isSprinting() && attacker.getAttackStrengthScale(0.5f) > 0.9f)
				++knockbackStrength;

			if (knockbackStrength > 0) {
				float yRot = attacker.getYRot();
				knockback(livingTarget, knockbackStrength, yRot);

				boolean targetIsPlayer = livingTarget instanceof Player;
				MobCategory targetType = livingTarget.getType().getCategory();

				if (livingTarget instanceof ServerPlayer sp)
					AllPackets.getChannel().sendToClient(new KnockbackPacket(yRot, knockbackStrength), sp);

				if ((targetType == MobCategory.MISC || targetType == MobCategory.CREATURE) && !targetIsPlayer)
					livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 9, true, false, false));

				attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
				attacker.setSprinting(false);
			}

			return InteractionResult.SUCCESS;
		});
	}

	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		return enchantment.is(Enchantments.KNOCKBACK);
	}

	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		ItemEnchantments enchants = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
		for (Holder<Enchantment> enchantment : enchants.keySet()) {
			if (!enchantment.is(Enchantments.KNOCKBACK))
				return false;
		}
		return true;
	}

	public static void knockback(LivingEntity target, double knockbackStrength, float yRot) {
		target.stopRiding();
		target.knockback(knockbackStrength * 0.5F, Mth.sin(yRot * Mth.DEG_TO_RAD), -Mth.cos(yRot * Mth.DEG_TO_RAD));
	}
}
