package com.pizazzpoints;

import net.runelite.api.gameval.InterfaceID;

/**
 * The four rooms of the arena, each with its own points. Listed in the order the game's own box
 * lists them, so the overlay reads the same way round.
 */
enum Room
{
	TELEKINETIC("Telekinetic", 1485,
		InterfaceID.MagictrainingTele.MAGICTRAIN_TELE_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_TELE_POINTS,
		InterfaceID.MagictrainingTele.CONTENT_TOP),
	ALCHEMIST("Alchemist", 1486,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_ALCH_POINTS,
		// The cupboard list the room needs shares this box, so only the points themselves go
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_PTS,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_B),
	ENCHANTMENT("Enchantment", 1488,
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_ENCH_POINTS,
		InterfaceID.MagictrainingEncha.CONTENT_TOP),
	GRAVEYARD("Graveyard", 1489,
		InterfaceID.MagictrainingGrave.MAGICTRAIN_GRAVE_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_GRAVE_POINTS,
		InterfaceID.MagictrainingGrave.CONTENT_TOP);

	private final String label;

	/**
	 * Where the points are kept. The four of them sit in the two vars the arena writes, and none of
	 * them is named in the cache, so they are read by number: thirteen bits for the telekinetic
	 * points and fourteen for the alchemist ones in the first var, fifteen for the enchantment
	 * points and thirteen for the graveyard ones in the second, which is the room order and the
	 * sizes the arena's own caps are set to.
	 */
	private final int varbit;

	/** The number in the room's own box, which is up while the room is being played. */
	private final int roomPoints;

	/** The number in the box in the entrance hall, which lists all four at once. */
	private final int hallPoints;

	/** What the room's own box reads its points off, and is hidden to take them off the screen. */
	private final int[] boxes;

	Room(String label, int varbit, int roomPoints, int hallPoints, int... boxes)
	{
		this.label = label;
		this.varbit = varbit;
		this.roomPoints = roomPoints;
		this.hallPoints = hallPoints;
		this.boxes = boxes;
	}

	String label()
	{
		return label;
	}

	int varbit()
	{
		return varbit;
	}

	int roomPoints()
	{
		return roomPoints;
	}

	int hallPoints()
	{
		return hallPoints;
	}

	int[] boxes()
	{
		return boxes;
	}
}
