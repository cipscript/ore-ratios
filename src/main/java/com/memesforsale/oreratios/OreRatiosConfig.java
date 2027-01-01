package com.memesforsale.oreratios;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("oreratios")
public interface OreRatiosConfig extends Config
{
	@ConfigItem(
		keyName = "showInInventory",
		name = "Show in inventory",
		description = "Show tooltips when hovering items in the inventory, including the inventory-side panel while banking.",
		position = 0
	)
	default boolean showInInventory()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showInBank",
		name = "Show in bank",
		description = "Show tooltips when hovering items inside the bank item container. "
			+ "The inventory-side panel while banking is always treated as inventory.",
		position = 1
	)
	default boolean showInBank()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showBarsPerTrip",
		name = "Show bars per trip",
		description = "Show the optimal 28-slot inventory split and bars-per-trip line.",
		position = 2
	)
	default boolean showBarsPerTrip()
	{
		return true;
	}

	@ConfigItem(
		keyName = "blastFurnaceMode",
		name = "Blast Furnace mode",
		description = "Halve coal per bar (rounded up) and calculate trip splits accordingly.",
		position = 3
	)
	default boolean blastFurnaceMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "coalBagMode",
		name = "Coal bag",
		description = "Assume a full coal bag (takes 1 inventory slot) when calculating trip splits. "
			+ "Holds 27 coal, or 36 with the Smithing cape perk.",
		position = 4
	)
	default CoalBagMode coalBagMode()
	{
		return CoalBagMode.NONE;
	}

	enum CoalBagMode
	{
		NONE("None", 0),
		COAL_BAG("Bag only (27)", OreData.COAL_BAG_CAPACITY),
		COAL_BAG_SMITHING_CAPE("+ Cape (36)", OreData.COAL_BAG_SMITHING_CAPE_CAPACITY);

		private final String label;
		private final int capacity;

		CoalBagMode(String label, int capacity)
		{
			this.label = label;
			this.capacity = capacity;
		}

		public int getCapacity()
		{
			return capacity;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigItem(
		keyName = "showBankTotals",
		name = "Show bank totals",
		description = "Using your banked ore and coal counts, show how many bars you can smelt and what would be left over. ",
		position = 6
	)
	default boolean showBankTotals()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankOverlay",
		name = "Bank overlay",
		description = "Show the bank overlay options sidebar. While enabled, bank sprites of the selected "
			+ "recipe's ores are marked with how many you still need to withdraw for one trip.",
		position = 7
	)
	default boolean bankOverlay()
	{
		return false;
	}
}
