package com.memesforsale.oreratios;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import java.util.function.IntUnaryOperator;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.TooltipComponent;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import net.runelite.client.util.ColorUtil;

/**
 * Follows the core Item Prices plugin (ItemPricesOverlay) hover-detection pattern:
 * read the last client menu entry in render(), confirm it targets an inventory/bank
 * item widget, extract the item id, and push a Tooltip via TooltipManager.
 */
public class OreRatiosOverlay extends Overlay
{
	private static final Color HEADER = new Color(255, 152, 31);   // recipe name
	private static final Color TEXT = Color.WHITE;                 // ratios
	private static final Color MUTED = new Color(200, 200, 200);   // trip line / notes
	// Near-opaque so chat/bank text behind the tooltip doesn't bleed through.
	private static final Color BACKGROUND = new Color(20, 20, 20, 240);

	private final Client client;
	private final OreRatiosConfig config;
	private final TooltipManager tooltipManager;
	private final ItemManager itemManager;

	@Inject
	OreRatiosOverlay(Client client, OreRatiosConfig config, TooltipManager tooltipManager, ItemManager itemManager)
	{
		this.client = client;
		this.config = config;
		this.tooltipManager = tooltipManager;
		this.itemManager = itemManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		// No tooltip while the right-click menu is open.
		if (client.isMenuOpen())
		{
			return null;
		}

		final MenuEntry[] menuEntries = client.getMenu().getMenuEntries();
		final int last = menuEntries.length - 1;
		if (last < 0)
		{
			return null;
		}

		final MenuEntry menuEntry = menuEntries[last];
		final MenuAction action = menuEntry.getType();
		final int widgetId = menuEntry.getParam1();
		final int groupId = WidgetUtil.componentToInterface(widgetId);

		switch (action)
		{
			case WIDGET_TARGET:
			case CC_OP:
			case CC_OP_LOW_PRIORITY:
				if ((groupId == InterfaceID.INVENTORY || groupId == InterfaceID.BANKSIDE) && config.showInInventory())
				{
					addTooltip(menuEntry);
				}
				else if (groupId == InterfaceID.BANKMAIN && config.showInBank())
				{
					addTooltip(menuEntry);
				}
				break;
			default:
				break;
		}

		return null;
	}

	private void addTooltip(MenuEntry menuEntry)
	{
		int itemId = menuEntry.getItemId();
		if (itemId <= 0)
		{
			final Widget widget = menuEntry.getWidget();
			if (widget != null)
			{
				itemId = widget.getItemId();
			}
		}
		if (itemId <= 0)
		{
			return;
		}

		// Map noted items and bank placeholders back to the base item.
		itemId = itemManager.canonicalize(itemId);

		final String text = itemId == ItemID.COAL
			? buildCoalTooltip()
			: buildOreTooltip(itemId);

		if (text != null)
		{
			final TooltipComponent component = new TooltipComponent();
			component.setText(text);
			component.setBackgroundColor(BACKGROUND);
			tooltipManager.add(new Tooltip(component));
		}
	}

	private String buildOreTooltip(int itemId)
	{
		final List<OreData> recipes = OreData.recipesFor(itemId);
		if (recipes.isEmpty())
		{
			return null;
		}

		final boolean bf = config.blastFurnaceMode();
		final int bagCoal = bagCoal();
		final IntUnaryOperator bank = bankCounter();
		final StringBuilder sb = new StringBuilder();

		for (final OreData recipe : recipes)
		{
			if (sb.length() > 0)
			{
				sb.append("</br>");
			}

			final boolean bfApplies = bf && recipe.getBaseCoalPerBar() > 0;
			sb.append(ColorUtil.wrapWithColorTag(
				recipe.getBarName() + " bar" + (bfApplies ? " (BF)" : "") + ": ", HEADER));
			sb.append(ColorUtil.wrapWithColorTag(recipe.recipeString(bf), TEXT));

			if (recipe == OreData.IRON && !bf)
			{
				sb.append(ColorUtil.wrapWithColorTag(" (50% w/o Ring of forging)", MUTED));
			}

			if (config.showBarsPerTrip())
			{
				sb.append("</br>");
				sb.append(ColorUtil.wrapWithColorTag("Trip: " + recipe.tripString(bf, bagCoal), MUTED));
			}

			if (bank != null && recipe.hasInputStock(bank))
			{
				sb.append("</br>");
				sb.append(ColorUtil.wrapWithColorTag(
					"Bank: " + bankSummary(recipe, bf, bagCoal, bank), TEXT));
			}
		}

		return sb.toString();
	}

	private String buildCoalTooltip()
	{
		final boolean bf = config.blastFurnaceMode();
		final StringBuilder sb = new StringBuilder();

		sb.append(ColorUtil.wrapWithColorTag(bf ? "BF coal per bar: " : "Coal per bar: ", HEADER));

		final StringBuilder ratios = new StringBuilder();
		for (final OreData recipe : OreData.coalRecipes())
		{
			if (ratios.length() > 0)
			{
				ratios.append(" | ");
			}
			ratios.append(recipe.getAbbrev()).append(" 1:").append(recipe.coalPerBar(bf));
		}
		sb.append(ColorUtil.wrapWithColorTag(ratios.toString(), TEXT));

		final IntUnaryOperator bank = bankCounter();
		if (bank != null)
		{
			final int bagCoal = bagCoal();

			int coalNeeded = 0;
			for (final OreData recipe : OreData.coalRecipes())
			{
				coalNeeded += recipe.coalForAllOre(bf, bank);
			}
			if (coalNeeded > 0)
			{
				final int diff = bank.applyAsInt(ItemID.COAL) - coalNeeded;
				sb.append("</br>");
				sb.append(ColorUtil.wrapWithColorTag("Coal needed for all ore: ", HEADER));
				sb.append(ColorUtil.wrapWithColorTag(Integer.toString(coalNeeded), TEXT));
				if (diff != 0)
				{
					sb.append(ColorUtil.wrapWithColorTag(
						diff > 0 ? " (" + diff + " spare)" : " (" + -diff + " short)", MUTED));
				}
			}

			boolean headerAdded = false;
			for (final OreData recipe : OreData.coalRecipes())
			{
				if (!recipe.hasInputStock(bank))
				{
					continue;
				}

				if (!headerAdded)
				{
					sb.append("</br>");
					sb.append(ColorUtil.wrapWithColorTag("Bank (all coal to one type):", HEADER));
					headerAdded = true;
				}

				sb.append("</br>");
				sb.append(ColorUtil.wrapWithColorTag(recipe.getAbbrev() + ": ", MUTED));
				sb.append(ColorUtil.wrapWithColorTag(bankSummary(recipe, bf, bagCoal, bank), TEXT));
			}
		}

		return sb.toString();
	}

	/** e.g. "5 trips | 84 bars (6 iron, 32 coal left)" or "0 bars (short on coal)". */
	private String bankSummary(OreData recipe, boolean bf, int bagCoal, IntUnaryOperator bank)
	{
		final int bars = recipe.bankBars(bf, bank);
		if (bars == 0)
		{
			return "0 bars (need " + recipe.missingInputs(bf, bank) + ")";
		}

		final int perTrip = recipe.barsPerTrip(bf, bagCoal);
		final int trips = (bars + perTrip - 1) / perTrip;
		final String leftover = recipe.bankLeftover(bf, bars, bank);
		return trips + (trips == 1 ? " trip" : " trips")
			+ " | " + bars + (bars == 1 ? " bar" : " bars")
			+ (leftover.isEmpty() ? "" : " (" + leftover + " left)");
	}

	private int bagCoal()
	{
		return config.coalBagMode().getCapacity();
	}

	private IntUnaryOperator bankCounter()
	{
		if (!config.showBankTotals())
		{
			return null;
		}
		final ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		return bank == null ? null : bank::count;
	}
}
