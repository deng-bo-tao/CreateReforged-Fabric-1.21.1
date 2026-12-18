package com.simibubi.create.content.processing.sequenced;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SequencedAssemblyRecipeSerializer implements RecipeSerializer<SequencedAssemblyRecipe> {
	private final MapCodec<SequencedAssemblyRecipe> CODEC = RecordCodecBuilder.mapCodec(
		i -> i.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(SequencedAssemblyRecipe::getIngredient),
			ProcessingOutput.CODEC.optionalFieldOf("transitional_item").forGetter(r -> Optional.ofNullable(r.transitionalItem)),
			ProcessingOutput.CODEC.optionalFieldOf("transitionalItem").forGetter(r -> Optional.empty()),
			SequencedRecipe.CODEC.listOf().fieldOf("sequence").forGetter(SequencedAssemblyRecipe::getSequence),
			ProcessingOutput.CODEC.listOf().fieldOf("results").forGetter(r -> r.resultPool),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("loops", 1).forGetter(SequencedAssemblyRecipe::getLoops)
		).apply(i, (ingredient, transitionalItemPrimary, transitionalItemFallback, sequence, results, loops) -> {
			SequencedAssemblyRecipe recipe = new SequencedAssemblyRecipe(this);
			recipe.ingredient = ingredient;
			recipe.transitionalItem = transitionalItemPrimary.or(() -> transitionalItemFallback).orElse(ProcessingOutput.EMPTY);
			recipe.sequence.addAll(sequence);
			recipe.resultPool.addAll(results);
			recipe.loops = loops;

			for (int j = 0; j < recipe.sequence.size(); j++)
				sequence.get(j).initFromSequencedAssembly(recipe, j == 0);

			return recipe;
		})
	);

	public final StreamCodec<RegistryFriendlyByteBuf, SequencedAssemblyRecipe> STREAM_CODEC = StreamCodec.composite(
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredient,
		SequencedRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()), SequencedAssemblyRecipe::getSequence,
		ProcessingOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), r -> r.resultPool,
		ProcessingOutput.STREAM_CODEC, r -> r.transitionalItem,
		ByteBufCodecs.VAR_INT, r -> r.loops,
		(ingredient, sequence, results, transitionalItem, loops) -> {
			SequencedAssemblyRecipe recipe = new SequencedAssemblyRecipe(this);
			recipe.ingredient = ingredient;
			recipe.getSequence().addAll(sequence);
			recipe.resultPool.addAll(results);
			recipe.transitionalItem = transitionalItem;
			recipe.loops = loops;
			return recipe;
		}
	);

	public SequencedAssemblyRecipeSerializer() {}

	@Override
	public @NotNull MapCodec<SequencedAssemblyRecipe> codec() {
		return CODEC;
	}

	@Override
	public @NotNull StreamCodec<RegistryFriendlyByteBuf, SequencedAssemblyRecipe> streamCodec() {
		return STREAM_CODEC;
	}
}
