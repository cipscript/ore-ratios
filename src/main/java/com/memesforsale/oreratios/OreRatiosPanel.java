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
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

/**
 * Bank overlay options. Settings here override the plugin config for the
 * bank withdraw overlay only; hover tooltips keep following the plugin config.
 */
public class OreRatiosPanel extends PluginPanel
{
	private final BankOverlaySettings settings;

	private final JComboBox<OreData> recipeBox = new JComboBox<>(OreData.values());
	private final JCheckBox blastFurnaceBox = new JCheckBox("Blast Furnace");
	private final JComboBox<OreRatiosConfig.CoalBagMode> coalBagBox =
		new JComboBox<>(OreRatiosConfig.CoalBagMode.values());
	private final JCheckBox bordersBox = new JCheckBox("Borders");
	private final JLabel summary = new JLabel();

	@Inject
	OreRatiosPanel(BankOverlaySettings settings, OreRatiosConfig config)
	{
		this.settings = settings;

		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Seed the coal bag from the global config; Blast Furnace always starts off.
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

	private void update()
	{
		final OreData recipe = (OreData) recipeBox.getSelectedItem();
		final boolean bf = blastFurnaceBox.isSelected();
		final OreRatiosConfig.CoalBagMode bag =
			(OreRatiosConfig.CoalBagMode) coalBagBox.getSelectedItem();

		settings.setRecipe(recipe);
		settings.setBlastFurnace(bf);
		settings.setCoalBagMode(bag);
		settings.setBorders(bordersBox.isSelected());

		summary.setText("<html>Trip: " + recipe.tripString(bf, bag.getCapacity()) + "</html>");
	}
}
