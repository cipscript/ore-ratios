package com.memesforsale.oreratios;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Ore Ratios",
	description = "Hover ores in inventory/bank to see coal per bar and the optimal 28-slot trip split",
	tags = {"smithing", "coal", "ore", "blast", "furnace", "tooltip", "bars"}
)
public class OreRatiosPlugin extends Plugin
{
	@Inject
	private OverlayManager overlayManager;

	@Inject
	private OreRatiosOverlay overlay;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
	}

	@Provides
	OreRatiosConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(OreRatiosConfig.class);
	}
}
