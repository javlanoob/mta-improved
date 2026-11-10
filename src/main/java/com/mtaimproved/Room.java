package com.mtaimproved;

import net.runelite.api.gameval.InterfaceID;

/**
 * The four rooms of the arena, each with its own points. Listed in the order the box in the entrance
 * hall lists them, so the overlay reads the same way round when it stands in for that one.
 */
enum Room
{
	TELEKINETIC("Telekinetic", "Tele", -1,
		InterfaceID.MagictrainingTele.MAGICTRAIN_TELE_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_TELE_POINTS,
		InterfaceID.MagictrainingTele.CONTENT_TOP,
		InterfaceID.MagictrainingTele.CONTENT_RIGHT),
	ALCHEMIST("Alchemist", "Alch", 2,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_ALCH_POINTS,
		InterfaceID.MagictrainingAlchem.CONTENTS,
		-1),
	ENCHANTMENT("Enchantment", "Ench", 0,
		InterfaceID.MagictrainingEncha.MAGICTRAIN_ENCHA_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_ENCH_POINTS,
		InterfaceID.MagictrainingEncha.CONTENT_TOP,
		InterfaceID.MagictrainingEncha.CONTENT_RIGHT),
	GRAVEYARD("Graveyard", "Grave", 1,
		InterfaceID.MagictrainingGrave.MAGICTRAIN_GRAVE_PTS,
		InterfaceID.MagictrainingMain.MAGICTRAIN_GRAVE_POINTS,
		InterfaceID.MagictrainingGrave.CONTENT_TOP,
		-1);

	/**
	 * The three rooms built into the arena are floors of one region, one room to a floor. The
	 * telekinetic theatre is not one of them: its maze is put together away from the building, so it
	 * is known by its box being loaded instead.
	 */
	static final int REGION = 13462;

	private final String label;

	/** The room's name cut down to the few letters that still say which room it is. */
	private final String shortLabel;

	/** The floor of the arena this room is, or -1 for the theatre, which is not one of them. */
	private final int plane;

	/**
	 * The number in the room's own box. The game only draws that box in the room it belongs to, so
	 * whether it is on screen is also what says which room the player is in.
	 */
	private final int points;

	/** The number for this room in the box in the entrance hall, which lists all four at once. */
	private final int hallPoints;

	/**
	 * The layer holding the room's points, hidden to take them off the screen. In three of the rooms
	 * this layer holds nothing else; the alchemist's also holds the cupboard table, which the overlay
	 * takes over rather than leaving half a box behind.
	 */
	private final int box;

	/**
	 * The room's side box, where it keeps the bonus the overlay now says: the theatre's count of
	 * mazes solved and the chamber's shape worth extra. -1 where a room's side box holds something
	 * else, the graveyard's bones to hand, which is left to the game.
	 */
	private final int bonusBox;

	Room(String label, String shortLabel, int plane, int points, int hallPoints, int box, int bonusBox)
	{
		this.label = label;
		this.shortLabel = shortLabel;
		this.plane = plane;
		this.points = points;
		this.hallPoints = hallPoints;
		this.box = box;
		this.bonusBox = bonusBox;
	}

	/** Whether this room is the floor of the arena a player standing here is on. */
	boolean isOn(int region, int plane)
	{
		return this.plane >= 0 && region == REGION && plane == this.plane;
	}

	String label()
	{
		return label;
	}

	String shortLabel()
	{
		return shortLabel;
	}

	int points()
	{
		return points;
	}

	int hallPoints()
	{
		return hallPoints;
	}

	int box()
	{
		return box;
	}

	int bonusBox()
	{
		return bonusBox;
	}
}
