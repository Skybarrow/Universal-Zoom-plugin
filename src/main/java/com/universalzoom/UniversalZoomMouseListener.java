
package com.universalzoom;

import java.awt.event.MouseWheelEvent;
import javax.inject.Inject;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ScriptID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.input.MouseWheelListener;

public class UniversalZoomMouseListener implements MouseWheelListener
{
    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private UniversalZoomConfig config;

    @Inject
    private UniversalZoomKeyListener keyListener;

    @Inject
    private ScrollableInterfaceDetector scrollableInterfaceDetector;

    @Override
    public MouseWheelEvent mouseWheelMoved(MouseWheelEvent event)
    {
        // The modifier key always takes priority.
        if (keyListener.isNormalScrolling())
        {
            return event;
        }

        // Restore normal scrolling over temporary scrollable interfaces.
        if (config.normalScrollingOverInterfaces()
                && scrollableInterfaceDetector.isMouseOverScrollableInterface())
        {
            return event;
        }

        // Otherwise, consume the event and use it for camera zoom.
        event.consume();

        final int rotation = event.getWheelRotation();

        if (rotation == 0)
        {
            return event;
        }

        clientThread.invokeLater(() ->
        {
            if (client.getGameState().getState()
                    < GameState.LOGGED_IN.getState())
            {
                return;
            }

            int smallZoom = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_SMALL
            );

            int bigZoom = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_BIG
            );

            int smallMin = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_SMALL_MIN
            );

            int smallMax = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_SMALL_MAX
            );

            int bigMin = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_BIG_MIN
            );

            int bigMax = client.getVarcIntValue(
                    VarClientID.CAMERA_ZOOM_BIG_MAX
            );

            // Preserve the previously tested zoom direction.
            int adjustment = -rotation * config.zoomIncrement();

            smallZoom = clamp(
                    smallZoom + adjustment,
                    smallMin,
                    smallMax
            );

            bigZoom = clamp(
                    bigZoom + adjustment,
                    bigMin,
                    bigMax
            );

            client.runScript(
                    ScriptID.CAMERA_DO_ZOOM,
                    smallZoom,
                    bigZoom
            );
        });

        return event;
    }

    private int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }
}
