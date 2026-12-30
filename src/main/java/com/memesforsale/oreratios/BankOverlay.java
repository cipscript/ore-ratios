package com.memesforsale.oreratios;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;
import net.runelite.client.ui.overlay.components.TextComponent;

/**
 * Marks bank sprites of the selected recipe's inputs with the number still
 * needed for one trip, live-counting down against the current inventory.
 */
public class BankOverlay extends WidgetItemOverlay
{
	private static final Color REMAINING = Color.CYAN;
	private static final Color DONE = Color.GREEN;

	private final Client client;
	private final ItemManager itemManager;
	private final OreRatiosConfig config;
	private final BankOverlaySettings settings;

	@Inject
	BankOverlay(Client client, ItemManager itemManager, OreRatiosConfig config, BankOverlaySettings settings)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.config = config;
		this.settings = settings;
		showOnBank();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (!config.bankOverlay())
		{
			return;
		}

		final int canonical = itemManager.canonicalize(itemId);
		final OreData recipe = settings.getRecipe();
		final boolean bf = config.blastFurnaceMode();
		final int bagCoal = config.coalBagMode().getCapacity();
		final int bars = recipe.barsPerTrip(bf, bagCoal);

		int needed = -1;
		for (final OreData.OreInput input : recipe.getInputs())
		{
			if (input.getItemId() == canonical)
			{
				needed = input.getCount() * bars;
				break;
			}
		}
		final int coalPerBar = recipe.coalPerBar(bf);
		if (canonical == ItemID.COAL && coalPerBar > 0)
		{
			needed = Math.max(0, coalPerBar * bars - bagCoal);
		}
		if (needed < 0)
		{
			return;
		}

		final ItemContainer inv = client.getItemContainer(InventoryID.INV);
		final int have = inv == null ? 0 : inv.count(canonical);
		final int toWithdraw = Math.max(0, needed - have);
		final Color color = toWithdraw == 0 ? DONE : REMAINING;
		final Rectangle bounds = widgetItem.getCanvasBounds();

		if (settings.isBorders())
		{
			graphics.setColor(color);
			// Grown outward so the border clears the withdraw number at the sprite's edge.
			graphics.drawRect(bounds.x - 2, bounds.y - 2, bounds.width + 4, bounds.height + 4);
		}

		graphics.setFont(FontManager.getRunescapeSmallFont());
		final TextComponent text = new TextComponent();
		text.setPosition(new Point(bounds.x, bounds.y + bounds.height));
		text.setText(Integer.toString(toWithdraw));
		text.setColor(color);
		text.render(graphics);
	}
}
