package com.memesforsale.oreratios;

import java.awt.Component;
import java.awt.Font;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

/**
 * Bank overlay options. Blast Furnace and coal bag read and write the plugin
 * config, so the panel, bank overlay and hover tooltips always agree.
 */
public class OreRatiosPanel extends PluginPanel
{
	private final BankOverlaySettings settings;
	private final OreRatiosConfig config;
	private final ConfigManager configManager;
	private boolean syncing;

	private final JComboBox<OreData> recipeBox = new JComboBox<>(OreData.values());
	private final JCheckBox blastFurnaceBox = new JCheckBox("Blast Furnace");
	private final JComboBox<OreRatiosConfig.CoalBagMode> coalBagBox =
		new JComboBox<>(OreRatiosConfig.CoalBagMode.values());
	private final JCheckBox bordersBox = new JCheckBox("Borders");
	private final JLabel summary = new JLabel();

	@Inject
	OreRatiosPanel(BankOverlaySettings settings, OreRatiosConfig config, ConfigManager configManager)
	{
		this.settings = settings;
		this.config = config;
		this.configManager = configManager;

		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		blastFurnaceBox.setSelected(config.blastFurnaceMode());
		coalBagBox.setSelectedItem(config.coalBagMode());
		recipeBox.setSelectedItem(settings.getRecipe());
		bordersBox.setSelected(settings.isBorders());

		recipeBox.setRenderer(new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index,
				boolean isSelected, boolean cellHasFocus)
			{
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				setText(((OreData) value).getBarName() + " bar");
				return this;
			}
		});

		final JLabel title = new JLabel("Bank overlay options");
		title.setFont(title.getFont().deriveFont(Font.BOLD));

		summary.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

		recipeBox.addActionListener(e -> update());
		blastFurnaceBox.addActionListener(e -> update());
		coalBagBox.addActionListener(e -> update());
		bordersBox.addActionListener(e -> update());

		addRow(title);
		addRow(new JLabel("Smelting"));
		addRow(recipeBox);
		addRow(blastFurnaceBox);
		addRow(new JLabel("Coal bag"));
		addRow(coalBagBox);
		addRow(bordersBox);
		addRow(summary);

		update();
	}

	private void addRow(JComponent c)
	{
		c.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(c);
		add(Box.createVerticalStrut(8));
	}

	/** Pull Blast Furnace / coal bag back from config after it changes elsewhere. Swing thread. */
	void syncFromConfig()
	{
		syncing = true;
		blastFurnaceBox.setSelected(config.blastFurnaceMode());
		coalBagBox.setSelectedItem(config.coalBagMode());
		update();
		syncing = false;
	}

	private void update()
	{
		final OreData recipe = (OreData) recipeBox.getSelectedItem();
		final boolean bf = blastFurnaceBox.isSelected();
		final OreRatiosConfig.CoalBagMode bag =
			(OreRatiosConfig.CoalBagMode) coalBagBox.getSelectedItem();

		if (!syncing)
		{
			configManager.setConfiguration("oreratios", "blastFurnaceMode", bf);
			configManager.setConfiguration("oreratios", "coalBagMode", bag);
		}
		settings.setRecipe(recipe);
		settings.setBorders(bordersBox.isSelected());

		summary.setText("<html>Trip: " + recipe.tripString(bf, bag.getCapacity()) + "</html>");
	}
}
