package com.simibubi.create.content.processing.sequenced;

import java.util.Arrays;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public class SequencedRecipe<T extends ProcessingRecipe<?>> {

	public static final Codec<SequencedRecipe<?>> CODEC = Recipe.CODEC
		.comapFlatMap(recipe -> recipe instanceof ProcessingRecipe<?> processing && recipe instanceof IAssemblyRecipe
				? DataResult.success(new SequencedRecipe<>(processing))
				: DataResult.error(() -> recipe.getClass().getSimpleName() + " is not supported in Sequenced Assembly"),
			SequencedRecipe::getRecipe
		);

	public static final StreamCodec<RegistryFriendlyByteBuf, SequencedRecipe<?>> STREAM_CODEC = Recipe.STREAM_CODEC
		.map(recipe -> {
				if (recipe instanceof ProcessingRecipe<?> processing && recipe instanceof IAssemblyRecipe)
					return new SequencedRecipe<>(processing);
				throw new DecoderException("Unexpected " + recipe.getClass().getSimpleName() + " not supported in Sequenced Assembly");
			},
			SequencedRecipe::getRecipe
		);

	private T wrapped;

	public SequencedRecipe(T wrapped) {
		this.wrapped = wrapped;
	}

	public IAssemblyRecipe getAsAssemblyRecipe() {
		return (IAssemblyRecipe) wrapped;
	}

	public T getRecipe() {
		return wrapped;
	}

	public void initFromSequencedAssembly(SequencedAssemblyRecipe parent, boolean isFirst) {
		if (getAsAssemblyRecipe().supportsAssembly()) {
			Ingredient transit = Ingredient.of(parent.getTransitionalItem());
			wrapped.getIngredients()
				.set(0, isFirst ? Ingredient.fromValues(ImmutableList.of(transit, parent.getIngredient()).stream().flatMap(i -> Arrays.stream(i.values))) : transit);
		}
	}

	public static SequencedRecipe<?> fromParsed(Recipe<?> recipe, SequencedAssemblyRecipe parent, int index) {
		if (recipe instanceof ProcessingRecipe<?> processingRecipe && recipe instanceof IAssemblyRecipe assemblyRecipe) {
			if (assemblyRecipe.supportsAssembly()) {
				Ingredient transit = Ingredient.of(parent.getTransitionalItem());
				processingRecipe.getIngredients()
					.set(0, index == 0 ? Ingredient.fromValues(ImmutableList.of(transit, parent.getIngredient()).stream().flatMap(i -> Arrays.stream(i.values))) : transit);
				return new SequencedRecipe<>(processingRecipe);
			}
		}
		throw new IllegalArgumentException("Not a supported recipe type");
	}

}
