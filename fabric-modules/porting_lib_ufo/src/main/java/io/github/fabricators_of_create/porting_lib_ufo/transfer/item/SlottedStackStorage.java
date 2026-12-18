package io.github.fabricators_of_create.porting_lib_ufo.transfer.item;

import java.util.Iterator;

import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;

import io.github.fabricators_of_create.porting_lib_ufo.transfer.TransferUtil;

public interface SlottedStackStorage extends SlottedStorage<ItemVariant> {
	/**
	 * Get the ItemStack currently stored in the given slot.
	 * This stack should never be modified.
	 * Use {@link #setStackInSlot(int, ItemStack)} for modification.
	 */
	ItemStack getStackInSlot(int slot);

	/**
	 * Set the stack in the given slot. Once set, the provided stack should NOT be mutated, as it is not copied.
	 */
	void setStackInSlot(int slot, ItemStack stack);

	/**
	 * Determines the maximum amount of items the given slot can hold.
	 */
	int getSlotLimit(int slot);


	/**
	 * Use {@link SlottedStackStorage#isItemValid(int, ItemVariant, int)} as a replacement which takes in an extra count parameter
	 */
	@Deprecated(forRemoval = true)
	default boolean isItemValid(int slot, ItemVariant resource) {
		return isItemValid(slot, resource, 1);
	}

	/**
	 * Determines if the given ItemVariant can be stored in the given slot.
	 * @param slot the slot the resource is in
	 * @param resource the resource to check.
	 * @param count Note: the count parameter isn't always passed, in these cases count will always be 1
	 * @return
	 */
	default boolean isItemValid(int slot, ItemVariant resource, int count) {
		return true;
	}

	/**
	 * Insert into a specific slot only.
	 */
	default long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		return getSlot(slot).insert(resource, maxAmount, transaction);
	}

	/**
	 * Extract from a specific slot only.
	 */
	default long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
		return getSlot(slot).extract(resource, maxAmount, transaction);
	}

	@Override
	default Iterator<StorageView<ItemVariant>> iterator() {
		//noinspection unchecked,rawtypes
		return (Iterator) getSlots().iterator();
	}

	// --- Forge IItemHandler compat (used by ported Create code) ---

	default ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (stack.isEmpty())
			return ItemStack.EMPTY;
		try (Transaction tx = TransferUtil.getTransaction()) {
			long inserted = getSlot(slot).insert(ItemVariant.of(stack), stack.getCount(), tx);
			if (!simulate)
				tx.commit();
			return stack.copyWithCount(stack.getCount() - (int) inserted);
		}
	}

	default ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount == 0)
			return ItemStack.EMPTY;
		ItemVariant resource = getSlot(slot).getResource();
		if (resource.isBlank())
			return ItemStack.EMPTY;
		try (Transaction tx = TransferUtil.getTransaction()) {
			long extracted = getSlot(slot).extract(resource, amount, tx);
			if (!simulate)
				tx.commit();
			return resource.toStack((int) extracted);
		}
	}

	default boolean isItemValid(int slot, ItemStack stack) {
		return isItemValid(slot, ItemVariant.of(stack), stack.getCount());
	}
}
