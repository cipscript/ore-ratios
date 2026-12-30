package com.memesforsale.oreratios;

import com.google.inject.Provides;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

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

	@Inject
	private BankOverlay bankOverlay;

	@Inject
	private GauntletsOverlay gauntletsOverlay;

	@Inject
	private OreRatiosConfig config;

	@Inject
	private ClientToolbar clientToolbar;

	private NavigationButton navButton;
	private OreRatiosPanel panel;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		overlayManager.add(bankOverlay);
		overlayManager.add(gauntletsOverlay);
		updateNavButton();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(bankOverlay);
		overlayManager.remove(gauntletsOverlay);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
			panel = null;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("oreratios".equals(event.getGroup()))
		{
			updateNavButton();
			final OreRatiosPanel p = panel;
			if (p != null)
			{
				SwingUtilities.invokeLater(p::syncFromConfig);
			}
		}
	}

	private void updateNavButton()
	{
		if (config.bankOverlay() && navButton == null)
		{
			panel = injector.getInstance(OreRatiosPanel.class);
			navButton = NavigationButton.builder()
				.tooltip("Ore Ratios")
				.icon(ImageUtil.loadImageResource(getClass(), "panel_icon.png"))
				.priority(7)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navButton);
		}
		else if (!config.bankOverlay() && navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
			panel = null;
		}
	}

	@Provides
	OreRatiosConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(OreRatiosConfig.class);
	}
}
