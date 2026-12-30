package com.memesforsale.oreratios;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/**
 * Blast Furnace gold reminder: highlights Goldsmith gauntlets in the inventory
 * while gold ore is carried, so they get equipped before the bars are made.
 */
public class GauntletsOverlay extends WidgetItemOverlay
{
	private static final Color BORDER = new Color(255, 215, 0);
	private static final Color FILL = new Color(255, 215, 0, 60);

	private final Client client;
	private final OreRatiosConfig config;
	private final BankOverlaySettings settings;

	@Inject
	GauntletsOverlay(Client client, OreRatiosConfig config, BankOverlaySettings settings)
	{
		this.client = client;
		this.config = config;
		this.settings = settings;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (itemId != ItemID.GAUNTLETS_OF_GOLDSMITHING
			|| !config.bankOverlay()
			|| !config.blastFurnaceMode()
			|| settings.getRecipe() != OreData.GOLD)
		{
			return;
		}

		final ItemContainer inv = client.getItemContainer(InventoryID.INV);
		if (inv == null || inv.count(ItemID.GOLD_ORE) == 0)
		{
			return;
		}

		final Rectangle b = widgetItem.getCanvasBounds();
		graphics.setColor(FILL);
		graphics.fill(b);
		graphics.setColor(BORDER);
		graphics.drawRect(b.x, b.y, b.width, b.height);
	}
}
