package com.mtaimproved;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "MTA Improved",
	description = "Puts your Mage Training Arena points in an overlay instead of the game's own box",
	tags = {"mage", "training", "arena", "mta", "pizazz", "pizzaz", "points", "magic", "infinity"}
)
public class MtaImprovedPlugin extends Plugin
{
	static final Room[] ROOMS = Room.values();

	/** The box in the entrance hall, which lists all four rooms at once. */
	private static final int HALL_BOX = InterfaceID.MagictrainingMain.CONTENTS;

	/** The five cupboard items, their coin values and the arrow marking the one that casts free. */
	private static final int[] ITEMS = {
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_ITEM1,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_ITEM2,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_ITEM3,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_ITEM4,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_ITEM5
	};

	/**
	 * The cupboard's five items, in the order its table lists them. The names are written into the
	 * interface rather than sent, so a slot is always the same item and only its price moves.
	 */
	private static final int[] ITEM_IDS = {
		ItemID.MAGICTRAINING_LEATHER_BOOTS,
		ItemID.MAGICTRAINING_ADAMANT_KITESHIELD,
		ItemID.MAGICTRAINING_ADAMANT_MED_HELM,
		ItemID.MAGICTRAINING_EMERALD,
		ItemID.MAGICTRAINING_RUNE_LONGSWORD
	};

	private static final int[] COSTS = {
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_COST1,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_COST2,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_COST3,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_COST4,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_ALCHEM_COST5
	};

	private static final int[] ARROWS = {
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_LAY1,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_LAY2,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_LAY3,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_LAY4,
		InterfaceID.MagictrainingAlchem.MAGICTRAIN_LAY5
	};

	/**
	 * The arena's ground floor, where the four doors and the reward shop are, along with the ground
	 * outside it. The box listing all four rooms belongs here.
	 */
	private static final int HALL_REGION = 13363;

	private static final Room[] NOTHING = new Room[0];

	/** No points known for a room, because nothing on screen has said what they are. */
	private static final int UNKNOWN = -1;

	/** Mazes to a run in the theatre: the fifth one solved is the one that pays the bonus. */
	static final int BONUS_MAZES = 5;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private MtaImprovedConfig config;

	@Inject
	private MtaImprovedOverlay overlay;

	/**
	 * The points last seen for each room. Only the game's own boxes know them, so a room's figure
	 * stands until something on screen says otherwise.
	 */
	private final int[] points = new int[ROOMS.length];

	/** Everything hidden to take the game's points off the screen, so only that is handed back. */
	private final Set<Integer> hidden = new HashSet<>();

	/** The cupboard table as it stands, best paying item first. Empty outside the alchemist's room. */
	private List<AlchemyItem> alchemy = Collections.emptyList();

	/** The shape the enchantment chamber is asking for, or null outside that room. */
	private Shape shape;

	/**
	 * Mazes solved in the theatre, as its own box counts them, or UNKNOWN away from the theatre.
	 */
	private int solved = UNKNOWN;

	/** The room being played, which is the room the player is standing in. */
	private Room room;

	/** Whether any of the arena's boxes are loaded, which is the arena and nowhere else. */
	private boolean inArena;

	@Provides
	MtaImprovedConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(MtaImprovedConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		clientThread.invoke(() ->
		{
			reset();
			update();
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);

		// Together on the client thread, because resetting forgets which boxes there are to hand back
		clientThread.invoke(() ->
		{
			restoreBoxes();
			reset();
		});
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();

		// The points belong to whoever is logged in, and the interfaces are gone either way
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			reset();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (MtaImprovedConfig.GROUP.equals(event.getGroup()) && !config.hideGameBox())
		{
			clientThread.invoke(this::restoreBoxes);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		update();
	}

	private void update()
	{
		Room was = room;
		boolean wasInArena = inArena;

		room = currentRoom();
		inArena = inArena();
		readPoints();
		readAlchemy();
		shape = room == Room.ENCHANTMENT ? bonusShape() : null;
		solved = room == Room.TELEKINETIC ? number(InterfaceID.MagictrainingTele.MAGICTRAIN_MAZE_NUMBER) : UNKNOWN;

		if (room != was || inArena != wasInArena)
		{
			log.debug("room {} arena {} at {} points {} alchemy {} shape {}", room, inArena, where(),
				Arrays.toString(points), alchemy.size(), shape);
		}
	}

	/**
	 * Takes the game's boxes off the screen every frame rather than every tick. The arena puts a box
	 * up part way through a tick, and a tick is several frames, so hiding it on the tick leaves it on
	 * screen for the few frames in between, which is the flash of the game's own box.
	 */
	@Subscribe
	public void onClientTick(ClientTick event)
	{
		if (config.hideGameBox())
		{
			hideBoxes();
		}
	}

	/** The same, the moment a box is built, so it is hidden before it is ever drawn. */
	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (config.hideGameBox())
		{
			hideBoxes();
		}
	}

	/**
	 * The room the player is standing in. Three of them are floors of the arena, so where the player
	 * is says which one; the telekinetic theatre is put together away from the building, so its box
	 * being loaded is what says they are in it.
	 * <p>
	 * Which boxes are loaded cannot answer this on its own. The arena keeps more than one of them
	 * loaded at a time, so going by that reads as being in two rooms at once.
	 */
	private Room currentRoom()
	{
		WorldPoint location = location();
		if (location == null)
		{
			return null;
		}

		for (Room candidate : ROOMS)
		{
			if (candidate.isOn(location.getRegionID(), location.getPlane()))
			{
				return candidate;
			}
		}

		return client.getWidget(InterfaceID.MagictrainingTele.UNIVERSE) != null ? Room.TELEKINETIC : null;
	}

	/** Whether the player is in the arena at all, which is the four rooms and the hall they open off. */
	private boolean inArena()
	{
		if (room != null)
		{
			return true;
		}

		WorldPoint location = location();
		if (location == null)
		{
			return false;
		}

		int region = location.getRegionID();
		if (region == Room.REGION)
		{
			return true;
		}

		// The ground outside the arena shares a region with its hall, so the box listing all four
		// rooms being loaded is what tells the two apart
		return region == HALL_REGION && client.getWidget(HALL_BOX) != null;
	}

	private WorldPoint location()
	{
		Player player = client.getLocalPlayer();
		return player == null ? null : player.getWorldLocation();
	}

	/** Only ever read for the log. */
	private String where()
	{
		WorldPoint location = location();
		return location == null ? "nowhere" : location.getRegionID() + "/" + location.getPlane();
	}

	/**
	 * Whether the game has a component on screen. A component hidden here counts as on screen, so
	 * the arrow marking the free item can still be read inside a box this has taken away.
	 */
	private boolean drawn(int component)
	{
		Widget widget = client.getWidget(component);
		if (widget == null)
		{
			return false;
		}

		for (Widget part = widget; part != null; part = part.getParent())
		{
			if (part.isSelfHidden() && !hidden.contains(part.getId()))
			{
				return false;
			}
		}

		return true;
	}

	/**
	 * Takes each room's points off whichever of the game's boxes is showing them. A room left unsaid
	 * keeps the figure it had, which is what lets the entrance hall still read right while the box
	 * listing all four is between being loaded and not.
	 */
	private void readPoints()
	{
		for (Room candidate : ROOMS)
		{
			int shown = number(candidate.points());
			if (shown < 0)
			{
				shown = number(candidate.hallPoints());
			}

			if (shown >= 0)
			{
				points[candidate.ordinal()] = shown;
			}
		}
	}

	/**
	 * The cupboard table, read off the game's own box so it is right through every rotation. Best
	 * paying item first, since that is the one worth going looking for.
	 */
	private void readAlchemy()
	{
		if (room != Room.ALCHEMIST)
		{
			alchemy = Collections.emptyList();
			return;
		}

		List<AlchemyItem> items = new ArrayList<>(ITEMS.length);
		for (int i = 0; i < ITEMS.length; i++)
		{
			String name = text(ITEMS[i]);
			int coins = number(COSTS[i]);
			if (name.isEmpty() || coins < 0)
			{
				continue;
			}

			// The game writes the name with a colon after it, which a column of its own does not need
			if (name.endsWith(":"))
			{
				name = name.substring(0, name.length() - 1);
			}

			items.add(new AlchemyItem(name, ITEM_IDS[i], coins, drawn(ARROWS[i])));
		}

		items.sort((one, other) -> Integer.compare(other.coins(), one.coins()));
		alchemy = items;
	}

	/**
	 * The shape the chamber is asking for, which is the one it has put on the right of the screen.
	 */
	private Shape bonusShape()
	{
		for (Shape candidate : Shape.values())
		{
			if (drawn(candidate.layer()))
			{
				return candidate;
			}
		}

		return null;
	}

	/**
	 * The number a box is showing, or -1 if it is not on screen or is not a number. Hiding a box
	 * leaves its text alone, so this reads the same whether the game's points are on screen or not.
	 */
	private int number(int component)
	{
		String text = text(component).replace(",", "");
		if (text.isEmpty() || text.length() > 9)
		{
			return UNKNOWN;
		}

		for (int i = 0; i < text.length(); i++)
		{
			if (!Character.isDigit(text.charAt(i)))
			{
				return UNKNOWN;
			}
		}

		return Integer.parseInt(text);
	}

	private String text(int component)
	{
		Widget widget = client.getWidget(component);
		return widget == null ? "" : Text.removeTags(widget.getText()).trim();
	}

	/**
	 * Hides every one of the arena's points boxes that is loaded, rather than only the room being
	 * played. The arena holds more than one of them loaded at a time, and a box for a room the player
	 * is not in is no more wanted on screen than the one for the room they are.
	 */
	private void hideBoxes()
	{
		for (Room candidate : ROOMS)
		{
			hide(candidate.box());
			if (candidate.bonusBox() >= 0)
			{
				hide(candidate.bonusBox());
			}
		}

		hide(HALL_BOX);
	}

	private void hide(int component)
	{
		Widget widget = client.getWidget(component);
		if (widget == null || widget.isSelfHidden())
		{
			return;
		}

		widget.setHidden(true);
		hidden.add(component);
	}

	/**
	 * Hands back only what was hidden here, so a box the game has its own reasons to hide stays that
	 * way.
	 */
	private void restoreBoxes()
	{
		for (int component : hidden)
		{
			Widget widget = client.getWidget(component);
			if (widget != null)
			{
				widget.setHidden(false);
			}
		}

		hidden.clear();
	}

	/**
	 * The rooms the overlay lists: the room being played, all four, or none of them, whichever the
	 * player asked for, and always all four in the hall, the same as the box this stands in for.
	 * Empty outside the arena, so the overlay is only up in it.
	 */
	Room[] shown()
	{
		if (!inArena)
		{
			return NOTHING;
		}

		// The hall is where the game lists all four, so that is what stands in for it
		if (room == null)
		{
			return ROOMS;
		}

		switch (config.rooms())
		{
			case ALL:
				return ROOMS;
			case NONE:
				return NOTHING;
			default:
				return new Room[]{room};
		}
	}

	/** The shape to enchant, or null when the player is not in the enchantment chamber. */
	Shape shape()
	{
		return shape;
	}

	/**
	 * How far along the run of mazes the theatre pays extra for the player is, or -1 away from the
	 * theatre. Every fifth maze solved is the one worth the bonus, and the theatre's own box counts
	 * the mazes rather than the run, so the run is what is left over when the fives are taken out.
	 */
	int bonus()
	{
		return solved < 0 ? -1 : solved % BONUS_MAZES;
	}

	/** The cupboard table, or empty when the player is not in the alchemist's room. */
	List<AlchemyItem> alchemy()
	{
		return alchemy;
	}

	int points(Room room)
	{
		return points[room.ordinal()];
	}

	/** What the rewards being saved for cost in a room, which is nothing if none are ticked. */
	int target(Room room)
	{
		int target = 0;
		for (Reward reward : Reward.values())
		{
			if (reward.chosen(config))
			{
				target += reward.cost(room);
			}
		}

		return target;
	}

	int needed(Room room)
	{
		return Math.max(0, target(room) - points(room));
	}

	private void reset()
	{
		Arrays.fill(points, 0);
		hidden.clear();
		alchemy = Collections.emptyList();
		shape = null;
		solved = UNKNOWN;
		room = null;
		inArena = false;
	}
}
