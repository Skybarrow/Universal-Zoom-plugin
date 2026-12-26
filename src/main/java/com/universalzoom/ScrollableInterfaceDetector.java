package com.universalzoom;

import java.awt.Rectangle;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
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

    private volatile boolean mouseOverScrollableInterface;

    /**
     * Updates the detector once per client tick.
     */
    public void update()
    {
        Point mousePosition = client.getMouseCanvasPosition();

        if (mousePosition == null)
        {
            mouseOverScrollableInterface = false;
            return;
        }

        Widget[] roots = client.getWidgetRoots();

        if (roots == null)
        {
            mouseOverScrollableInterface = false;
            return;
        }

        Set<Widget> visited = Collections.newSetFromMap(
                new IdentityHashMap<Widget, Boolean>()
        );

        for (Widget root : roots)
        {
            if (containsScrollableWidget(root, mousePosition, visited))
            {
                mouseOverScrollableInterface = true;
                return;
            }
        }

        mouseOverScrollableInterface = false;
    }

    /**
     * Searches a widget and its descendants for a widget
     * underneath the mouse that should receive normal scrolling.
     */
    private boolean containsScrollableWidget(
            Widget widget,
            Point mousePosition,
            Set<Widget> visited
    )
    {
        if (widget == null
                || !visited.add(widget)
                || widget.isHidden())
        {
            return false;
        }

        int groupId = widget.getId() >>> 16;

        boolean isChatbox =
                groupId == InterfaceID.CHATBOX;

        boolean isMinimap =
                groupId == InterfaceID.ORBS;

        boolean isInventory =
                groupId == InterfaceID.INVENTORY;

        boolean isWorldMap =
                groupId == InterfaceID.WORLDMAP;

        Rectangle bounds = widget.getBounds();

        boolean mouseOverWidget =
                bounds != null
                        && bounds.width > 0
                        && bounds.height > 0
                        && bounds.contains(
                        mousePosition.getX(),
                        mousePosition.getY()
                );

        // WORLD MAP:
        // Always restore normal RuneLite scrolling.
        if (isWorldMap && mouseOverWidget)
        {
            return true;
        }

        // CHATBOX:
        // Respect the user's configuration.
        if (isChatbox)
        {
            if (!config.universalZoomOverChatbox()
                    && mouseOverWidget)
            {
                return true;
            }
        }

        // MINIMAP:
        // Respect the user's configuration.
        if (isMinimap)
        {
            if (!config.universalZoomOverMinimap()
                    && mouseOverWidget)
            {
                return true;
            }
        }

        // INVENTORY:
        // Always retain Universal Zoom behavior.
        if (!isChatbox
                && !isMinimap
                && !isInventory
                && !isWorldMap)
        {
            // Preserve normal scrolling over other
            // temporary scrollable interfaces.
            if (config.normalScrollingOverInterfaces()
                    && mouseOverWidget
                    && widget.getScrollHeight() > widget.getHeight())
            {
                return true;
            }
        }

        // Search static children.
        Widget[] staticChildren = widget.getStaticChildren();

        if (staticChildren != null)
        {
            for (Widget child : staticChildren)
            {
                if (containsScrollableWidget(
                        child,
                        mousePosition,
                        visited))
                {
                    return true;
                }
            }
        }

        // Search dynamic children.
        Widget[] dynamicChildren = widget.getDynamicChildren();

        if (dynamicChildren != null)
        {
            for (Widget child : dynamicChildren)
            {
                if (containsScrollableWidget(
                        child,
                        mousePosition,
                        visited))
                {
                    return true;
                }
            }
        }

        // Search nested descendants.
        Widget[] nestedChildren = widget.getNestedChildren();

        if (nestedChildren != null)
        {
            for (Widget child : nestedChildren)
            {
                if (containsScrollableWidget(
                        child,
                        mousePosition,
                        visited))
                {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Returns whether the mouse is currently over an interface
     * that should receive normal RuneLite scrolling.
     */
    public boolean isMouseOverScrollableInterface()
    {
        return mouseOverScrollableInterface;
    }

    public void reset()
    {
        mouseOverScrollableInterface = false;
    }
}