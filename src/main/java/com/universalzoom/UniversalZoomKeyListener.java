
package com.universalzoom;

import java.awt.event.KeyEvent;
import javax.inject.Inject;
import javax.inject.Singleton;

import net.runelite.client.config.Keybind;
import net.runelite.client.input.KeyListener;

@Singleton
public class UniversalZoomKeyListener implements KeyListener
{
    @Inject
    private UniversalZoomConfig config;

    private boolean modifierDown;
    private boolean normalScrollingToggled;

    @Override
    public void keyPressed(KeyEvent event)
    {
        Keybind modifier = config.modifierKey();

        if (!modifier.matches(event) || modifierDown)
        {
            return;
        }

        modifierDown = true;

        if (config.modifierMode() == ZoomModifierMode.TOGGLE)
        {
            normalScrollingToggled = !normalScrollingToggled;
        }
    }

    @Override
    public void keyReleased(KeyEvent event)
    {
        Keybind modifier = config.modifierKey();

        if (modifier.matches(event))
        {
            modifierDown = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent event)
    {
        // Not used.
    }

    @Override
    public void focusLost()
    {
        reset();
    }

    public boolean isNormalScrolling()
    {
        if (config.modifierMode() == ZoomModifierMode.HOLD)
        {
            return modifierDown;
        }

        return normalScrollingToggled;
    }

    public void reset()
    {
        modifierDown = false;
        normalScrollingToggled = false;
    }
}
