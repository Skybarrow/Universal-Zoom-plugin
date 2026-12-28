
package com.universalzoom;

import java.awt.Rectangle;
import javax.inject.Inject;
import javax.inject.Singleton;

import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

@Singleton
public class ScrollableInterfaceDetector
{
    @Inject
    private Client client;

    @Inject
    private UniversalZoomConfig config;

    private volatile boolean mouseOverZoomTarget;

    // The six permanent side-panel panes supported by Universal Zoom.
    private static final int[] ZOOM_PANE_GROUP_IDS =
            {
                    InterfaceID.INVENTORY,
                    InterfaceID.COMBAT_INTERFACE,
                    InterfaceID.STATS,
                    InterfaceID.WORNITEMS,
                    InterfaceID.PRAYERBOOK,
                    InterfaceID.MAGIC_SPELLBOOK
            };

    /**
     * Updates the detector once per client tick.
     * Only the six designated side-panel panes, and optionally
     * the chatbox and minimap, are eligible for Universal Zoom.
     * No recursive widget-tree traversal is performed.
     */
    public void update()
    {
        Point mousePosition = client.getMouseCanvasPosition();

        if (mousePosition == null)
        {
            mouseOverZoomTarget = false;
            return;
        }

        // The world map always retains normal RuneLite scrolling.
        if (isMouseOverGroup(InterfaceID.WORLDMAP, mousePosition))
        {
            mouseOverZoomTarget = false;
            return;
        }

        // Check the six permanent side-panel panes.
        for (int groupId : ZOOM_PANE_GROUP_IDS)
        {
            if (isMouseOverGroup(groupId, mousePosition))
            {
                mouseOverZoomTarget = true;
                return;
            }
        }

        // Chatbox behavior remains controlled by its checkbox.
        if (config.universalZoomOverChatbox()
                && isMouseOverGroup(InterfaceID.CHATBOX, mousePosition))
        {
            mouseOverZoomTarget = true;
            return;
        }

        // Minimap behavior remains controlled by its checkbox.
        if (config.universalZoomOverMinimap()
                && isMouseOverGroup(InterfaceID.ORBS, mousePosition))
        {
            mouseOverZoomTarget = true;
            return;
        }

        // All other areas retain normal RuneLite scrolling.
        mouseOverZoomTarget = false;
    }

    /**
     * Checks the bounds of a single interface root without
     * traversing its children.
     */
    private boolean isMouseOverGroup(int groupId, Point mousePosition)
    {
        Widget widget = client.getWidget(groupId, 0);

        if (widget == null || widget.isHidden())
        {
            return false;
        }

        Rectangle bounds = widget.getBounds();

        return bounds != null
                && bounds.width > 0
                && bounds.height > 0
                && bounds.contains(
                mousePosition.getX(),
                mousePosition.getY()
        );
    }

    /**
     * Returns whether the mouse is over an area where
     * Universal Zoom is permitted.
     */
    public boolean isMouseOverZoomTarget()
    {
        return mouseOverZoomTarget;
    }

    public void reset()
    {
        mouseOverZoomTarget = false;
    }
}
