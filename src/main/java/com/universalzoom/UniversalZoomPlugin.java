package com.universalzoom;

import com.google.inject.Provides;
import javax.inject.Inject;

import net.runelite.api.events.ClientTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
		name = "Universal Zoom",
		description = "Preserves scroll-wheel camera zoom functionality when the mouse cursor is hovering over permanent UI elements (inventory pane, chatbox, minimap)",
		tags = {"camera", "zoom", "mouse", "scroll"}
)
public class UniversalZoomPlugin extends Plugin
{
	@Inject
	private MouseManager mouseManager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private UniversalZoomMouseListener mouseWheelListener;

	@Inject
	private UniversalZoomKeyListener keyListener;

	@Inject
	private ScrollableInterfaceDetector scrollableInterfaceDetector;

	@Inject
	private UniversalZoomConfig config;

	@Provides
	UniversalZoomConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(UniversalZoomConfig.class);
	}

	@Override
	protected void startUp()
	{
		keyListener.reset();
		scrollableInterfaceDetector.reset();

		keyManager.registerKeyListener(keyListener);

		mouseManager.registerMouseWheelListener(
				0,
				mouseWheelListener
		);
	}

	@Override
	protected void shutDown()
	{
		mouseManager.unregisterMouseWheelListener(
				mouseWheelListener
		);

		keyManager.unregisterKeyListener(keyListener);

		keyListener.reset();
		scrollableInterfaceDetector.reset();
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		// Always update so the chatbox and minimap settings
		// work independently of temporary interface detection.
		scrollableInterfaceDetector.update();
	}
}