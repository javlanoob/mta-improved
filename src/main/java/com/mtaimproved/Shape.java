package com.mtaimproved;

import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;

/**
 * The four shapes of the enchantment chamber. The game puts the one worth enchanting on the right of
 * the screen by unhiding its layer, so whichever layer is up is the shape being asked for.
 */
enum Shape
{
	CUBE("Cube",
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_LAYCUBE,
		ItemID.MAGICTRAINING_ENCHAN_CUBE),
	CYLINDER("Cylinder",
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_LAYCYL,
		ItemID.MAGICTRAINING_ENCHAN_CYLINDER),
	PENTAMID("Pentamid",
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_LAYPENT,
		ItemID.MAGICTRAINING_ENCHAN_PENTAMID),
	ICOSAHEDRON("Icosahedron",
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_LAYICO,
		ItemID.MAGICTRAINING_ENCHAN_ICOSAHENDRON);

	private final String label;
	private final int layer;
	private final int item;

	Shape(String label, int layer, int item)
	{
		this.label = label;
		this.layer = layer;
		this.item = item;
	}

	String label()
	{
		return label;
	}

	int layer()
	{
		return layer;
	}

	int item()
	{
		return item;
	}
}
