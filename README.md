**Universal Zoom**

Universal Zoom is a RuneLite plugin for Old School RuneScape that allows the mouse wheel to control camera zoom regardless of where the cursor is positioned on the game screen.

The plugin is designed to make camera zooming more convenient while preserving RuneLite's normal scrolling behavior when interacting with temporary, scrollable interfaces.


**Features**

Universal camera zoom: Use the mouse wheel to zoom the game camera without needing to position the cursor over the main game viewport.

Configurable zoom increment: Adjust how much the camera zooms with each mouse-wheel movement.

Automatic interface detection: Automatically restores normal RuneLite scrolling when the cursor is positioned over a temporary scrollable interface, such as the bank, skill guides, or Quest List.

Permanent interface exemptions: The chatbox, inventory pane, and minimap are excluded from automatic scrolling detection. Universal Zoom remains active over these areas.

Configurable modifier key: Temporarily restore normal scrolling anywhere on the screen using a configurable keyboard modifier.

Hold and toggle modes: Choose whether the modifier must be held down or pressed once to toggle normal scrolling.

Camera plugin compatibility: Works alongside RuneLite's Camera plugin and respects its expanded camera zoom limits.


**Configuration**

Universal Zoom provides the following settings in the RuneLite configuration panel:

*Setting - Description - Default Value*

Zoom increment - Controls the amount of camera zoom per scroll increment - 50

Modifier key - Keyboard key used to restore normal scrolling - Ctrl

Modifier behavior - Selects between Hold and Toggle modes - Hold

Normal scroll over interfaces - Enables automatic detection of temporary scrollable interfaces and restores normal scrolling behavior when the mouse cursor hovers over them - Enabled

Universal Zoom over chatbox - Determines if Universal Zoom should remain active when hovering over the chatbox (disabling this reverts to normal scrolling behavior for the chatbox without needing to use the modifier key) - Enabled

Universal Zoom over minimap - Determines if Universal Zoom should remain active when hovering over the minimap (disabling this reverts to normal scrolling behavior for the minimap without needing to use the modifier key) - Enabled


**How It Works**

Universal Zoom uses RuneLite's mouse-wheel input handling to intercept scrolling events before they are processed by the normal interface behavior.

1. Mouse-wheel interception

The UniversalZoomMouseListener receives mouse-wheel events and determines whether they should be used for camera zoom or passed through for normal RuneLite scrolling.

When camera zoom is active, the listener consumes the mouse-wheel event and schedules the camera adjustment on RuneLite's client thread.

2. Camera zoom adjustment

The plugin reads the current camera zoom values and their corresponding minimum and maximum limits.

It then calculates the adjustment using the configured zoom increment and applies the resulting values through RuneLite's existing camera zoom script.

This approach preserves compatibility with the Camera plugin and its expanded zoom limits.

3. Automatic scrollable-interface detection

The ScrollableInterfaceDetector examines RuneLite's active widget hierarchy on each client tick.

It searches widget roots and their static, dynamic, and nested children to identify visible widgets that:

Have valid screen bounds.

Contain the current mouse position.

Have scrollable content extending beyond their visible height.

When a qualifying widget is detected, the plugin allows the mouse-wheel event to pass through to RuneLite, restoring normal scrolling automatically.

The chatbox, inventory, and minimap interface groups are explicitly excluded from this detection process so that Universal Zoom remains active over these normally open interface elements.

4. Modifier-key handling

The UniversalZoomKeyListener monitors the configured keyboard modifier and maintains its current state.

It supports both hold and toggle behavior. It also resets its state when keyboard focus is lost, preventing the modifier from becoming stuck in an active state.

5. Plugin lifecycle management

The UniversalZoomPlugin manages registration and removal of the mouse-wheel and keyboard listeners.

When the plugin starts, the listeners are registered and the detection state is initialized. When the plugin stops, listeners are unregistered and their states are reset, allowing normal RuneLite behavior to resume.


**Source Code Overview**

The plugin is organized into the following Java classes:

File; Responsibility

UniversalZoomPlugin.java; Main plugin class, configuration provisioning, listener registration, and client-tick updates.

UniversalZoomConfig.java; Defines the user-configurable settings.

UniversalZoomMouseListener.java; Intercepts mouse-wheel events and applies camera zoom adjustments.

UniversalZoomKeyListener.java; Handles modifier-key input and hold/toggle behavior.

ScrollableInterfaceDetector.java; Detects temporary scrollable interfaces and excludes the chatbox, inventory, and minimap.

ZoomModifierMode.java; Defines the available modifier-key operating modes.

Compatibility and Design Considerations; Universal Zoom is designed to operate alongside RuneLite's existing camera functionality rather than replace it.


The plugin uses RuneLite's existing camera zoom script and respects the camera zoom limits currently configured by the client.

Automatic interface detection is updated on each client tick, allowing the plugin to respond as interfaces open, close, and change.

The modifier key provides an additional manual override for situations where normal scrolling is desired regardless of cursor position.