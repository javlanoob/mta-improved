package com.pizazzpoints;

/**
 * What the arena sells, and what each of its rooms charges for it. The runes it also sells cost a
 * point or two and are bought with whatever is left over, so they are not worth saving towards and
 * are left out.
 * <p>
 * A wand past the first is handed the wand below it as well as the points, which costs no points of
 * its own, so working up through the tiers one at a time is a matter of ticking each of them.
 */
enum Reward
{
	BEGINNER_WAND("Beginner wand", 30, 30, 300, 30),
	APPRENTICE_WAND("Apprentice wand", 60, 60, 600, 60),
	TEACHER_WAND("Teacher wand", 150, 200, 1500, 150),
	MASTER_WAND("Master wand", 240, 240, 2400, 240),
	INFINITY_BOOTS("Infinity boots", 120, 120, 1200, 120),
	INFINITY_GLOVES("Infinity gloves", 175, 225, 1500, 175),
	INFINITY_HAT("Infinity hat", 350, 400, 3000, 350),
	INFINITY_TOP("Infinity top", 400, 450, 4000, 400),
	INFINITY_BOTTOMS("Infinity bottoms", 450, 500, 5000, 450),
	MAGES_BOOK("Mage's book", 500, 550, 6000, 500),
	RUNE_POUCH("Rune pouch", 150, 200, 1500, 150),
	BONES_TO_PEACHES("Bones to Peaches", 200, 300, 2000, 200);

	private final String label;

	/** What it costs in each room, in the order the rooms are listed. */
	private final int[] costs;

	Reward(String label, int telekinetic, int alchemist, int enchantment, int graveyard)
	{
		this.label = label;
		this.costs = new int[]{telekinetic, alchemist, enchantment, graveyard};
	}

	String label()
	{
		return label;
	}

	int cost(Room room)
	{
		return costs[room.ordinal()];
	}

	/**
	 * Whether this is one of the rewards being saved towards. Asked of each of them in turn rather
	 * than looked up, since what the settings hold is a tick box per reward.
	 */
	boolean chosen(PizazzPointsConfig config)
	{
		switch (this)
		{
			case BEGINNER_WAND:
				return config.beginnerWand();
			case APPRENTICE_WAND:
				return config.apprenticeWand();
			case TEACHER_WAND:
				return config.teacherWand();
			case MASTER_WAND:
				return config.masterWand();
			case INFINITY_BOOTS:
				return config.infinityBoots();
			case INFINITY_GLOVES:
				return config.infinityGloves();
			case INFINITY_HAT:
				return config.infinityHat();
			case INFINITY_TOP:
				return config.infinityTop();
			case INFINITY_BOTTOMS:
				return config.infinityBottoms();
			case MAGES_BOOK:
				return config.magesBook();
			case RUNE_POUCH:
				return config.runePouch();
			case BONES_TO_PEACHES:
				return config.bonesToPeaches();
			default:
				return false;
		}
	}
}
