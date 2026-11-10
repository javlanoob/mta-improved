package com.mtaimproved;

/**
 * A line of the alchemist's cupboard table: what the item is called, what alchemising it pays, and
 * whether it is the one the game is pointing its arrow at, which costs no runes to cast on.
 */
class AlchemyItem
{
	private final String name;
	private final int item;
	private final int coins;
	private final boolean free;

	AlchemyItem(String name, int item, int coins, boolean free)
	{
		this.name = name;
		this.item = item;
		this.coins = coins;
		this.free = free;
	}

	String name()
	{
		return name;
	}

	/** The arena's own copy of the item, which is what the cupboard hands out. */
	int item()
	{
		return item;
	}

	int coins()
	{
		return coins;
	}

	boolean free()
	{
		return free;
	}
}
