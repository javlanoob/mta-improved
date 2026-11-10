package com.mtaimproved;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(MtaImprovedConfig.GROUP)
public interface MtaImprovedConfig extends Config
{
	String GROUP = "mtaimproved";

	enum Display
	{
		POINTS,
		NEEDED,
		BOTH
	}

	/** What the overlay lists while the player is in one of the four rooms. */
	enum Rooms
	{
		CURRENT,
		ALL,
		NONE
	}

	@ConfigSection(
		name = "Saving for",
		description = "The rewards the points still needed are counted against",
		position = 10,
		closedByDefault = true
	)
	String rewards = "rewards";

	@ConfigItem(
		keyName = "display",
		name = "Show",
		description = "The points you have, how many are still needed for what you are saving for, or both",
		position = 1
	)
	default Display display()
	{
		return Display.POINTS;
	}

	@ConfigItem(
		keyName = "rooms",
		name = "In a room",
		description = "Whether a room lists itself, the way the game's box does, all four, or nothing at all",
		position = 2
	)
	default Rooms rooms()
	{
		return Rooms.CURRENT;
	}

	@ConfigItem(
		keyName = "shortLabels",
		name = "Short names & icons",
		description = "Cuts each room's name down to a few letters and writes the alchemist's items and the shape to enchant as their icons, for a box that takes up next to no room",
		position = 3
	)
	default boolean shortLabels()
	{
		return false;
	}

	@ConfigItem(
		keyName = "alchemyItems",
		name = "Alchemist's items",
		description = "Lists what each cupboard item pays, best first, with the one that casts free in green",
		position = 5
	)
	default boolean alchemyItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideGameBox",
		name = "Hide the game's box",
		description = "Takes the arena's own points box off the screen, since the overlay says the same",
		position = 6
	)
	default boolean hideGameBox()
	{
		return true;
	}

	@ConfigItem(
		keyName = "beginnerWand",
		name = "Beginner wand",
		description = "30 telekinetic, 30 alchemist, 300 enchantment, 30 graveyard",
		position = 11,
		section = rewards
	)
	default boolean beginnerWand()
	{
		return false;
	}

	@ConfigItem(
		keyName = "apprenticeWand",
		name = "Apprentice wand",
		description = "60 telekinetic, 60 alchemist, 600 enchantment, 60 graveyard",
		position = 12,
		section = rewards
	)
	default boolean apprenticeWand()
	{
		return false;
	}

	@ConfigItem(
		keyName = "teacherWand",
		name = "Teacher wand",
		description = "150 telekinetic, 200 alchemist, 1500 enchantment, 150 graveyard",
		position = 13,
		section = rewards
	)
	default boolean teacherWand()
	{
		return false;
	}

	@ConfigItem(
		keyName = "masterWand",
		name = "Master wand",
		description = "240 telekinetic, 240 alchemist, 2400 enchantment, 240 graveyard",
		position = 14,
		section = rewards
	)
	default boolean masterWand()
	{
		return false;
	}

	@ConfigItem(
		keyName = "infinityBoots",
		name = "Infinity boots",
		description = "120 telekinetic, 120 alchemist, 1200 enchantment, 120 graveyard",
		position = 15,
		section = rewards
	)
	default boolean infinityBoots()
	{
		return false;
	}

	@ConfigItem(
		keyName = "infinityGloves",
		name = "Infinity gloves",
		description = "175 telekinetic, 225 alchemist, 1500 enchantment, 175 graveyard",
		position = 16,
		section = rewards
	)
	default boolean infinityGloves()
	{
		return false;
	}

	@ConfigItem(
		keyName = "infinityHat",
		name = "Infinity hat",
		description = "350 telekinetic, 400 alchemist, 3000 enchantment, 350 graveyard",
		position = 17,
		section = rewards
	)
	default boolean infinityHat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "infinityTop",
		name = "Infinity top",
		description = "400 telekinetic, 450 alchemist, 4000 enchantment, 400 graveyard",
		position = 18,
		section = rewards
	)
	default boolean infinityTop()
	{
		return false;
	}

	@ConfigItem(
		keyName = "infinityBottoms",
		name = "Infinity bottoms",
		description = "450 telekinetic, 500 alchemist, 5000 enchantment, 450 graveyard",
		position = 19,
		section = rewards
	)
	default boolean infinityBottoms()
	{
		return false;
	}

	@ConfigItem(
		keyName = "magesBook",
		name = "Mage's book",
		description = "500 telekinetic, 550 alchemist, 6000 enchantment, 500 graveyard",
		position = 20,
		section = rewards
	)
	default boolean magesBook()
	{
		return false;
	}

	@ConfigItem(
		keyName = "runePouch",
		name = "Rune pouch",
		description = "150 telekinetic, 200 alchemist, 1500 enchantment, 150 graveyard",
		position = 21,
		section = rewards
	)
	default boolean runePouch()
	{
		return false;
	}

	@ConfigItem(
		keyName = "bonesToPeaches",
		name = "Bones to Peaches",
		description = "200 telekinetic, 300 alchemist, 2000 enchantment, 200 graveyard",
		position = 22,
		section = rewards
	)
	default boolean bonesToPeaches()
	{
		return false;
	}
}
