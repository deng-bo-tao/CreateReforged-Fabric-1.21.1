package com.simibubi.create.content.equipment.clipboard;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.NBTHelper;

import io.github.fabricators_of_create.porting_lib_ufo.util.NBTSerializer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public class ClipboardEntry {

	public static final Codec<ClipboardEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.BOOL.fieldOf("checked").forGetter(c -> c.checked),
		ComponentSerialization.CODEC.fieldOf("text").forGetter(c -> c.text),
		ItemStack.OPTIONAL_CODEC.fieldOf("icon").forGetter(c -> c.icon),
		Codec.INT.fieldOf("item_amount").forGetter(c -> c.itemAmount)
	).apply(i, (checked, text, icon, itemAmount) -> {
		ClipboardEntry entry = new ClipboardEntry(checked, text.copy());
		if (!icon.isEmpty())
			entry.displayItem(icon, itemAmount);
		return entry;
	}));

	public static final StreamCodec<RegistryFriendlyByteBuf, ClipboardEntry> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, c -> c.checked,
		ComponentSerialization.STREAM_CODEC, c -> c.text,
		ItemStack.OPTIONAL_STREAM_CODEC, c -> c.icon,
		ByteBufCodecs.INT, c -> c.itemAmount,
		(checked, text, icon, itemAmount) -> {
			ClipboardEntry entry = new ClipboardEntry(checked, text.copy());
			if (!icon.isEmpty())
				entry.displayItem(icon, itemAmount);
			return entry;
		}
	);

	public boolean checked;
	public MutableComponent text;
	public ItemStack icon;
	public int itemAmount;

	public ClipboardEntry(boolean checked, MutableComponent text) {
		this.checked = checked;
		this.text = text;
		this.icon = ItemStack.EMPTY;
		this.itemAmount = 0;
	}

	public ClipboardEntry displayItem(ItemStack icon) {
		this.icon = icon;
		this.itemAmount = icon.getCount();
		return this;
	}

	public ClipboardEntry displayItem(ItemStack icon, int amount) {
		this.icon = icon;
		this.itemAmount = amount;
		return this;
	}

	public static List<List<ClipboardEntry>> readAll(ItemStack clipboardItem) {
		CompoundTag tag = clipboardItem.getOrDefault(AllDataComponents.CLIPBOARD_EDITING, null);
		if (tag == null)
			return new ArrayList<>();
		return NBTHelper.readCompoundList(tag.getList("Pages", Tag.TAG_COMPOUND), pageTag -> NBTHelper
			.readCompoundList(pageTag.getList("Entries", Tag.TAG_COMPOUND), ClipboardEntry::readNBT));
	}

	public static List<ClipboardEntry> getLastViewedEntries(ItemStack heldItem) {
		List<List<ClipboardEntry>> pages = ClipboardEntry.readAll(heldItem);
		if (pages.isEmpty())
			return new ArrayList<>();
		int page = heldItem.has(AllDataComponents.CLIPBOARD_EDITING)
			? Math.max(0, Math.min(heldItem.get(AllDataComponents.CLIPBOARD_EDITING)
				.getInt("PreviouslyOpenedPage"), pages.size() - 1))
			: 0;
		List<ClipboardEntry> entries = pages.get(page);
		return entries;
	}

	public static void saveAll(List<List<ClipboardEntry>> entries, ItemStack clipboardItem) {
		CompoundTag tag = ItemHelper.getOrCreateComponent(clipboardItem, AllDataComponents.CLIPBOARD_EDITING, new CompoundTag());
		tag.put("Pages", NBTHelper.writeCompoundList(entries, list -> {
			CompoundTag pageTag = new CompoundTag();
			pageTag.put("Entries", NBTHelper.writeCompoundList(list, ClipboardEntry::writeNBT));
			return pageTag;
		}));
	}

	public CompoundTag writeNBT() {
		CompoundTag nbt = new CompoundTag();
		nbt.putBoolean("Checked", checked);
		nbt.putString("Text", Component.Serializer.toJson(text, Create.getRegistryAccess()));
		nbt.putInt("ItemAmount", itemAmount);
		if (icon.isEmpty())
			return nbt;
		nbt.put("Icon", NBTSerializer.serializeNBT(icon));
		return nbt;
	}

	public static ClipboardEntry readNBT(CompoundTag tag) {
		ClipboardEntry clipboardEntry =
			new ClipboardEntry(tag.getBoolean("Checked"), Component.Serializer.fromJson(tag.getString("Text"), Create.getRegistryAccess()));
		if (tag.contains("Icon")) {
			ItemStack icon = ItemStack.parseOptional(Create.getRegistryAccess(), tag.getCompound("Icon"));
			if (tag.contains("ItemAmount"))
				clipboardEntry.displayItem(icon, tag.getInt("ItemAmount"));
			else
				clipboardEntry.displayItem(icon);
		}
		return clipboardEntry;
	}

}
