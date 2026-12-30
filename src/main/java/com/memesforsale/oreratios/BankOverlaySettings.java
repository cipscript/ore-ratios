package com.memesforsale.oreratios;

import javax.inject.Singleton;

/**
 * The bank overlay's selected recipe and border toggle, configured from the
 * side panel. Blast Furnace and coal bag live in the plugin config.
 * Written on the Swing thread, read on the client thread by the overlay,
 * hence volatile fields.
 */
@Singleton
public class BankOverlaySettings
{
	private volatile OreData recipe = OreData.STEEL;
	private volatile boolean borders = true;

	public OreData getRecipe()
	{
		return recipe;
	}

	public void setRecipe(OreData recipe)
	{
		this.recipe = recipe;
	}

	public boolean isBorders()
	{
		return borders;
	}

	public void setBorders(boolean borders)
	{
		this.borders = borders;
	}
}
