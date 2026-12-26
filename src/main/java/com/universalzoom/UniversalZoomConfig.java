package com.universalzoom;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;

@ConfigGroup("universalzoom")
public interface UniversalZoomConfig extends Config
{
	@Range(min = 1, max = 500)
	@ConfigItem(
			keyName = "zoomIncrement",
			name = "Zoom increment",
			description = "Amount the camera zoom changes with each scroll step",
			position = 0
	)
	default int zoomIncrement()
	{
		return 25;
	}

	@ConfigItem(
			keyName = "modifierKey",
			name = "Modifier key",
			description = "Key used to temporarily restore normal scrolling",
			position = 1
	)
	default Keybind modifierKey()
	{
		return Keybind.CTRL;
	}

	@ConfigItem(
			keyName = "modifierMode",
			name = "Modifier behavior",
			description = "Choose whether the modifier must be held or toggled. Recommended to keep on Hold",
			position = 2
	)
	default ZoomModifierMode modifierMode()
	{
		return ZoomModifierMode.HOLD;
	}

	@ConfigItem(
			keyName = "normalScrollingOverInterfaces",
			name = "Normal scrolling over interfaces",
			description = "Automatically use normal scrolling over temporary scrollable interfaces (bank, skill guides, quest list, world map, etc.). Recommended to keep enabled",
			position = 3
	)
	default boolean normalScrollingOverInterfaces()
	{
		return true;
	}

	@ConfigItem(
			keyName = "universalZoomOverChatbox",
			name = "Universal Zoom over chatbox",
			description = "Use Universal Zoom when the mouse is over the chatbox. Disable to restore normal RuneLite scrolling.",
			position = 4
	)
	default boolean universalZoomOverChatbox()
	{
		return true;
	}

	@ConfigItem(
			keyName = "universalZoomOverMinimap",
			name = "Universal Zoom over minimap",
			description = "Use Universal Zoom when the mouse is over the minimap. Disable to restore normal RuneLite scrolling.",
			position = 5
	)
	default boolean universalZoomOverMinimap()
	{
		return true;
	}
}