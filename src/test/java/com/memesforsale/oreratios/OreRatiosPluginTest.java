package com.memesforsale.oreratios;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class OreRatiosPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(OreRatiosPlugin.class);
		RuneLite.main(args);
	}
}
