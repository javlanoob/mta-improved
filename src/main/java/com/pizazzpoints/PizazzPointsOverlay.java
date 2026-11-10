package com.pizazzpoints;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

class PizazzPointsOverlay extends OverlayPanel
{
	/** What the points are read in once a room has enough of them for everything picked. */
	private static final Color ENOUGH = new Color(0, 200, 83);

	private final PizazzPointsPlugin plugin;
	private final PizazzPointsConfig config;

	@Inject
	PizazzPointsOverlay(PizazzPointsPlugin plugin, PizazzPointsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		addMenuEntry(MenuAction.RUNELITE_OVERLAY_CONFIG, OverlayManager.OPTION_CONFIGURE, "Pizazz Points overlay");
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.isShowing())
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Pizazz Points")
			.color(Color.WHITE)
			.build());

		for (Room room : PizazzPointsPlugin.ROOMS)
		{
			int points = plugin.points(room);
			int target = plugin.target(room);
			int needed = plugin.needed(room);

			// Nothing picked to save towards leaves the points to speak for themselves, which is also
			// what the one setting is for
			boolean counting = target > 0 && config.display() != PizazzPointsConfig.Display.POINTS;
			String right;
			if (!counting)
			{
				right = format(points);
			}
			else if (config.display() == PizazzPointsConfig.Display.NEEDED)
			{
				right = format(needed);
			}
			else
			{
				right = format(points) + " / " + format(target);
			}

			panelComponent.getChildren().add(LineComponent.builder()
				.left(room.label())
				.right(right)
				.rightColor(counting && needed == 0 ? ENOUGH : Color.WHITE)
				.build());
		}

		// Wide enough for the enchantment points, which run into the thousands, beside their room
		panelComponent.setPreferredSize(new Dimension(150, 0));
		return super.render(graphics);
	}

	private static String format(int points)
	{
		return String.format("%,d", points);
	}
}
