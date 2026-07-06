package com.memesforsale.oreratios;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

/**
 * Furnace smelting recipes, keyed for lookup by any ore they consume.
 *
 * Slots per bar = sum(ore counts) + coal per bar.
 * Bars per trip = floor(28 / slotsPerBar).
 */
public enum OreData
{
	// Enum order = display order when an ore maps to multiple recipes (e.g. iron, copper).
	BRONZE("Bronze", "Bronze", 0,
		new OreInput("tin", ItemID.TIN_ORE, 1),
		new OreInput("copper", ItemID.COPPER_ORE, 1)),

	BLURITE("Blurite", "Blurite", 0,
		new OreInput("blurite", ItemID.BLURITE_ORE, 1)),

	IRON("Iron", "Iron", 0,
		new OreInput("iron", ItemID.IRON_ORE, 1)),

	SILVER("Silver", "Silver", 0,
		new OreInput("silver", ItemID.SILVER_ORE, 1)),

	LEAD("Lead", "Lead", 0,
		new OreInput("lead", ItemID.LEAD_ORE, 2)),

	STEEL("Steel", "Steel", 2,
		new OreInput("iron", ItemID.IRON_ORE, 1)),

	GOLD("Gold", "Gold", 0,
		new OreInput("gold", ItemID.GOLD_ORE, 1)),

	LOVAKITE("Lovakite", "Lovak", 2,
		new OreInput("lovakite", ItemID.LOVAKITE_ORE, 1)),

	MITHRIL("Mithril", "Mith", 4,
		new OreInput("mithril", ItemID.MITHRIL_ORE, 1)),

	CUPRONICKEL("Cupronickel", "Cupro", 0,
		new OreInput("copper", ItemID.COPPER_ORE, 2),
		new OreInput("nickel", ItemID.NICKEL_ORE, 1)),

	ADAMANTITE("Adamantite", "Addy", 6,
		new OreInput("adamantite", ItemID.ADAMANTITE_ORE, 1)),

	RUNITE("Runite", "Rune", 8,
		new OreInput("runite", ItemID.RUNITE_ORE, 1));

	public static final int INVENTORY_SIZE = 28;
	public static final int COAL_BAG_CAPACITY = 27;
	public static final int COAL_BAG_SMITHING_CAPE_CAPACITY = 36;

	private final String barName;
	private final String abbrev;
	private final int baseCoalPerBar;
	private final OreInput[] inputs;

	private static final Map<Integer, List<OreData>> BY_ORE_ID;
	private static final List<OreData> COAL_RECIPES;

	static
	{
		final Map<Integer, List<OreData>> byOre = new HashMap<>();
		final List<OreData> coalRecipes = new ArrayList<>();

		for (final OreData recipe : values())
		{
			for (final OreInput input : recipe.inputs)
			{
				byOre.computeIfAbsent(input.itemId, k -> new ArrayList<>()).add(recipe);
			}
			if (recipe.baseCoalPerBar > 0)
			{
				coalRecipes.add(recipe);
			}
		}

		byOre.replaceAll((k, v) -> Collections.unmodifiableList(v));
		BY_ORE_ID = Collections.unmodifiableMap(byOre);
		COAL_RECIPES = Collections.unmodifiableList(coalRecipes);
	}

	OreData(String barName, String abbrev, int baseCoalPerBar, OreInput... inputs)
	{
		this.barName = barName;
		this.abbrev = abbrev;
		this.baseCoalPerBar = baseCoalPerBar;
		this.inputs = inputs;
	}

	/** All recipes consuming the given ore item id (empty list if not an ore tracked). */
	public static List<OreData> recipesFor(int itemId)
	{
		return BY_ORE_ID.getOrDefault(itemId, Collections.emptyList());
	}

	/** Recipes that consume coal, in enum order, used for the Coal hover summary. */
	public static List<OreData> coalRecipes()
	{
		return COAL_RECIPES;
	}

	public String getBarName()
	{
		return barName;
	}

	public String getAbbrev()
	{
		return abbrev;
	}

	public int getBaseCoalPerBar()
	{
		return baseCoalPerBar;
	}

	public List<OreInput> getInputs()
	{
		return Collections.unmodifiableList(Arrays.asList(inputs));
	}

	/** Coal per bar; Blast Furnace halves coal usage, rounded up. */
	public int coalPerBar(boolean blastFurnace)
	{
		return blastFurnace ? (baseCoalPerBar + 1) / 2 : baseCoalPerBar;
	}

	public int orePerBar()
	{
		int total = 0;
		for (final OreInput input : inputs)
		{
			total += input.count;
		}
		return total;
	}

	public int slotsPerBar(boolean blastFurnace)
	{
		return orePerBar() + coalPerBar(blastFurnace);
	}

	/**
	 * Max bars per 28-slot trip. A coal bag (bagCoal > 0) takes one slot and supplies
	 * up to bagCoal coal before inventory coal is needed; it is ignored for recipes
	 * that use no coal.
	 */
	public int barsPerTrip(boolean blastFurnace, int bagCoal)
	{
		final int coal = coalPerBar(blastFurnace);
		if (bagCoal <= 0 || coal == 0)
		{
			return INVENTORY_SIZE / slotsPerBar(blastFurnace);
		}

		final int slots = INVENTORY_SIZE - 1;
		int bars = slots / orePerBar();
		while (bars > 0 && bars * orePerBar() + Math.max(0, bars * coal - bagCoal) > slots)
		{
			bars--;
		}
		return bars;
	}

	/** e.g. "1 iron + 2 coal", "2 copper + 1 nickel", "2 lead", "1 silver". */
	public String recipeString(boolean blastFurnace)
	{
		final StringBuilder sb = new StringBuilder();
		for (final OreInput input : inputs)
		{
			if (sb.length() > 0)
			{
				sb.append(" + ");
			}
			sb.append(input.count).append(' ').append(input.shortName);
		}
		final int coal = coalPerBar(blastFurnace);
		if (coal > 0)
		{
			sb.append(" + ").append(coal).append(" coal");
		}
		return sb.toString();
	}

	/** e.g. "9 iron + 18 coal = 9 bars (27/28)", "18 iron + 9 coal + coal bag = 18 bars (28/28)". */
	public String tripString(boolean blastFurnace, int bagCoal)
	{
		final int coal = coalPerBar(blastFurnace);
		final boolean useBag = bagCoal > 0 && coal > 0;
		final int bars = barsPerTrip(blastFurnace, useBag ? bagCoal : 0);
		final StringBuilder sb = new StringBuilder();
		for (final OreInput input : inputs)
		{
			if (sb.length() > 0)
			{
				sb.append(" + ");
			}
			sb.append(input.count * bars).append(' ').append(input.shortName);
		}
		final int invCoal = useBag ? Math.max(0, coal * bars - bagCoal) : coal * bars;
		if (invCoal > 0)
		{
			sb.append(" + ").append(invCoal).append(" coal");
		}
		if (useBag)
		{
			sb.append(" + coal bag");
		}
		sb.append(" = ").append(bars).append(bars == 1 ? " bar" : " bars");
		final int slotsUsed = orePerBar() * bars + invCoal + (useBag ? 1 : 0);
		sb.append(" (").append(slotsUsed).append('/').append(INVENTORY_SIZE).append(')');
		return sb.toString();
	}

	/**
	 * Max bars smeltable from current bank stock, limited by whichever input runs out
	 * first (each ore input, plus coal for coal recipes). {@code bankCount} maps an
	 * item id to its banked quantity.
	 */
	public int bankBars(boolean blastFurnace, java.util.function.IntUnaryOperator bankCount)
	{
		int bars = Integer.MAX_VALUE;
		for (final OreInput input : inputs)
		{
			bars = Math.min(bars, bankCount.applyAsInt(input.itemId) / input.count);
		}
		final int coal = coalPerBar(blastFurnace);
		if (coal > 0)
		{
			bars = Math.min(bars, bankCount.applyAsInt(ItemID.COAL) / coal);
		}
		return bars == Integer.MAX_VALUE ? 0 : bars;
	}

	/** Coal required to smelt every banked ore of this recipe (ignores banked coal). */
	public int coalForAllOre(boolean blastFurnace, java.util.function.IntUnaryOperator bankCount)
	{
		int bars = Integer.MAX_VALUE;
		for (final OreInput input : inputs)
		{
			bars = Math.min(bars, bankCount.applyAsInt(input.itemId) / input.count);
		}
		return bars == Integer.MAX_VALUE ? 0 : bars * coalPerBar(blastFurnace);
	}

	/** Inputs the bank lacks for even one bar, e.g. "tin" or "nickel, coal". */
	public String missingInputs(boolean blastFurnace, java.util.function.IntUnaryOperator bankCount)
	{
		final StringBuilder sb = new StringBuilder();
		for (final OreInput input : inputs)
		{
			if (bankCount.applyAsInt(input.itemId) < input.count)
			{
				if (sb.length() > 0)
				{
					sb.append(", ");
				}
				sb.append(input.shortName);
			}
		}
		final int coal = coalPerBar(blastFurnace);
		if (coal > 0 && bankCount.applyAsInt(ItemID.COAL) < coal)
		{
			if (sb.length() > 0)
			{
				sb.append(", ");
			}
			sb.append("coal");
		}
		return sb.toString();
	}

	/** True if the bank holds at least one of any ore this recipe consumes. */
	public boolean hasInputStock(java.util.function.IntUnaryOperator bankCount)
	{
		for (final OreInput input : inputs)
		{
			if (bankCount.applyAsInt(input.itemId) > 0)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Leftover stock after smelting {@code bars} bars, e.g. "6 iron, 32 coal left".
	 * Empty string when nothing is left over.
	 */
	public String bankLeftover(boolean blastFurnace, int bars, java.util.function.IntUnaryOperator bankCount)
	{
		final StringBuilder sb = new StringBuilder();
		for (final OreInput input : inputs)
		{
			final int left = bankCount.applyAsInt(input.itemId) - bars * input.count;
			if (left > 0)
			{
				if (sb.length() > 0)
				{
					sb.append(", ");
				}
				sb.append(left).append(' ').append(input.shortName);
			}
		}
		final int coal = coalPerBar(blastFurnace);
		if (coal > 0)
		{
			final int leftCoal = bankCount.applyAsInt(ItemID.COAL) - bars * coal;
			if (leftCoal > 0)
			{
				if (sb.length() > 0)
				{
					sb.append(", ");
				}
				sb.append(leftCoal).append(" coal");
			}
		}
		return sb.toString();
	}

	static final class OreInput
	{
		private final String shortName;
		private final int itemId;
		private final int count;

		OreInput(String shortName, int itemId, int count)
		{
			this.shortName = shortName;
			this.itemId = itemId;
			this.count = count;
		}

		public String getShortName()
		{
			return shortName;
		}

		public int getItemId()
		{
			return itemId;
		}

		public int getCount()
		{
			return count;
		}
	}
}
