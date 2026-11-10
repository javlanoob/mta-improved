package com.pizazzpoints;

import com.google.inject.Provides;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "Pizazz Points",
	description = "Puts your Mage Training Arena points in an overlay instead of the game's own box",
	tags = {"mage", "training", "arena", "mta", "pizazz", "pizzaz", "points", "magic", "infinity"}
)
public class PizazzPointsPlugin extends Plugin
{
	static final Room[] ROOMS = Room.values();

	private static final Reward[] REWARDS = Reward.values();

	/** The whole arena, rooms and entrance hall alike, which sit on floors of one region. */
	private static final int ARENA_REGION = 13462;

	/** The box in the entrance hall, which is nothing but the four points. */
	private static final int HALL_BOX = InterfaceID.MagictrainingMain.CONTENTS;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private PizazzPointsConfig config;

	@Inject
	private PizazzPointsOverlay overlay;

	private final int[] points = new int[ROOMS.length];

	/** The parts of the game's boxes taken off the screen, so that they can be put back. */
	private final Set<Integer> hidden = new HashSet<>();

	/**
	 * Whether the vars the points are read from are the right ones. They are not named in the cache,
	 * so what settles it is the arena's own boxes: the first one to read differently is taken at its
	 * word from then on, and the numbers it gives are kept for the rooms whose boxes are not up.
	 */
	private boolean trustVars;

	/** Whether the arena was underfoot this tick, worked out the once rather than on every frame. */
	private boolean inArena;

	@Provides
	PizazzPointsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PizazzPointsConfig.class);
	}

	@Override
	protected void startUp()
	{
		reset();
		overlayManager.add(overlay);
		clientThread.invoke(this::update);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clientThread.invoke(this::restoreBoxes);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			// The points belong to whoever logs in next, and the boxes are gone along with the world
			reset();
			hidden.clear();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (event.getGroup().equals("pizazzpoints") && !config.hideGameBox())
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
		inArena = inArena();
		readPoints();

		if (config.hideGameBox())
		{
			hideBoxes();
		}
	}

	/**
	 * What each room is standing at. The vars carry all four of them wherever the player is, so the
	 * overlay still has something to say away from the arena and on the first tick after a login.
	 * A box of the game's own that is up is read as well, since that is the arena itself speaking.
	 */
	private void readPoints()
	{
		for (Room room : ROOMS)
		{
			int index = room.ordinal();

			if (trustVars)
			{
				points[index] = client.getVarbitValue(room.varbit());
			}

			int shown = shownPoints(room);
			if (shown < 0)
			{
				continue;
			}

			if (shown != points[index])
			{
				trustVars = false;
				points[index] = shown;
			}
		}
	}

	/**
	 * The points the game has on screen for a room, or less than nothing if it has none. The room's
	 * own box comes first, since it is the one that is up while the points are being earned.
	 */
	private int shownPoints(Room room)
	{
		int shown = number(room.roomPoints());
		return shown < 0 ? number(room.hallPoints()) : shown;
	}

	/**
	 * The number a text widget holds, or less than nothing if it holds anything else. A hidden box is
	 * read the same as one on screen, so taking the game's boxes off the screen costs nothing here.
	 */
	private int number(int component)
	{
		Widget widget = client.getWidget(component);
		if (widget == null)
		{
			return -1;
		}

		String text = Text.removeTags(widget.getText()).replace(",", "").trim();
		if (text.isEmpty())
		{
			return -1;
		}

		for (int i = 0; i < text.length(); i++)
		{
			if (text.charAt(i) < '0' || text.charAt(i) > '9')
			{
				return -1;
			}
		}

		try
		{
			return Integer.parseInt(text);
		}
		catch (NumberFormatException ignored)
		{
			return -1;
		}
	}

	/**
	 * Takes the arena's own points off the screen. The rooms whose box holds nothing else lose the
	 * box itself, and the alchemist's room, whose box carries the cupboard list as well, loses only
	 * the points. The game builds its boxes back as the player moves between rooms, so this is done
	 * again every tick rather than the once.
	 */
	private void hideBoxes()
	{
		for (Room room : ROOMS)
		{
			for (int component : room.boxes())
			{
				hide(component);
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
	 * Puts back what was taken off the screen, and only that, so a box the game is keeping hidden for
	 * its own reasons is left where it is.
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

	/** Whether the arena is underfoot, which is the one place the points mean anything. */
	private boolean inArena()
	{
		Player player = client.getLocalPlayer();
		return player != null && player.getWorldLocation().getRegionID() == ARENA_REGION;
	}

	boolean isShowing()
	{
		return client.getGameState() == GameState.LOGGED_IN && (inArena || config.showOutsideArena());
	}

	int points(Room room)
	{
		return points[room.ordinal()];
	}

	/** What the rewards being saved towards come to in a room, or nothing if none are picked. */
	int target(Room room)
	{
		int target = 0;
		for (Reward reward : REWARDS)
		{
			if (reward.chosen(config))
			{
				target += reward.cost(room);
			}
		}

		return target;
	}

	/** How many points a room is still short of what is being saved towards. */
	int needed(Room room)
	{
		return Math.max(0, target(room) - points(room));
	}

	private void reset()
	{
		for (int i = 0; i < points.length; i++)
		{
			points[i] = 0;
		}

		trustVars = true;
		inArena = false;
	}
}
