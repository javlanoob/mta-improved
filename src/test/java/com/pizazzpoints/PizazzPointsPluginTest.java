package com.pizazzpoints;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PizazzPointsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(PizazzPointsPlugin.class);
		RuneLite.main(args);
	}
}
