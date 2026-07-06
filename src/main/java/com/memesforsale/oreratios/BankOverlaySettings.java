package com.memesforsale.oreratios;

import javax.inject.Singleton;

/**
 * The bank overlay's selected recipe and option overrides, configured from
 * the side panel. Overrides the plugin config for the bank overlay only.
 * Written on the Swing thread, read on the client thread by the overlay,
 * hence volatile fields.
 */
@Singleton
public class BankOverlaySettings
{
	private volatile OreData recipe = OreData.STEEL;
	private volatile boolean blastFurnace;
	private volatile OreRatiosConfig.CoalBagMode coalBagMode = OreRatiosConfig.CoalBagMode.NONE;
	private volatile boolean borders = true;

	public OreData getRecipe()
	{
		return recipe;
	}

	public void setRecipe(OreData recipe)
	{
		this.recipe = recipe;
	}

	public boolean isBlastFurnace()
	{
		return blastFurnace;
	}

	public void setBlastFurnace(boolean blastFurnace)
	{
		this.blastFurnace = blastFurnace;
	}

	public OreRatiosConfig.CoalBagMode getCoalBagMode()
	{
		return coalBagMode;
	}

	public void setCoalBagMode(OreRatiosConfig.CoalBagMode coalBagMode)
	{
		this.coalBagMode = coalBagMode;
	}

	public boolean isBorders()
	{
		return borders;
	}

	public void setBorders(boolean borders)
	{
		this.borders = borders;
	}

	public int bagCoal()
	{
		return coalBagMode.getCapacity();
	}
}
