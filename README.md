**Universal Zoom**

Universal Zoom is a RuneLite plugin for Old School RuneScape that allows the mouse wheel to zoom the camera even when the cursor is positioned over the inventory pane, prayer pane, other non-scrollable character panes, the chatbox, and the minimap.

**Features**

Configurable zoom increment: Adjust how much the camera zooms with each mouse-wheel movement.

Configurable modifier key: Temporarily restore normal scrolling anywhere on the screen using a configurable keyboard modifier (used to scroll chatbox and zoom minimap).

Options for Chatbox and Minimap: Option to disable the plugin effect for the chatbox and minimap if you would prefer the default behavior without needing to use the modifier key.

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


How It Works

Universal Zoom uses RuneLite's mouse-wheel input handling to intercept scrolling events and selectively convert them into camera zoom adjustments. Its behavior is determined by the location of the mouse cursor, the plugin configuration, and the state of the configured modifier key.

1. Mouse-wheel interception

The UniversalZoomMouseListener receives mouse-wheel events and determines whether they should be used for camera zoom or passed through to RuneLite for normal scrolling.

Universal Zoom is active over six designated side-panel interfaces:

Inventory

Combat Options

Skills

Worn Equipment

Prayer

Magic

The chatbox and minimap can also use Universal Zoom, with each controlled independently through its corresponding configuration checkbox.

When Universal Zoom is active, the listener consumes the mouse-wheel event and schedules the camera adjustment on RuneLite's client thread. Otherwise, the event is passed through so RuneLite can handle normal scrolling.

2. Camera zoom adjustment

The plugin reads the current camera zoom values and their corresponding minimum and maximum limits.

It calculates the adjustment using the configured zoom increment, then applies the resulting values through RuneLite's existing camera zoom script.

This approach preserves compatibility with the Camera plugin, including its expanded zoom limits, while allowing the user to control the amount of zoom applied with each scroll step.

3. Lightweight interface detection

The ScrollableInterfaceDetector determines whether the mouse is positioned over an interface where Universal Zoom is permitted.

Rather than recursively examining RuneLite's entire widget hierarchy, the detector checks the screen bounds of the root widgets belonging to the six supported side-panel interfaces.

The chatbox and minimap are checked separately, based on their respective configuration settings.

The detector updates its result on each client tick and makes that information available to the mouse-wheel listener. This direct interface lookup avoids unnecessary widget traversal and keeps the detection process lightweight.

Other unsupported or temporary interfaces, including the bank and skill guides, retain normal scrolling.

4. Modifier-key handling

The UniversalZoomKeyListener monitors the configured keyboard modifier and maintains its current state.

It supports both hold and toggle behavior. When the modifier is active, normal RuneLite scrolling is restored over the supported interfaces without changing the plugin's behavior elsewhere.

The listener also resets its state when keyboard focus is lost, preventing the modifier from becoming stuck in an active state.

5. Plugin lifecycle management

The UniversalZoomPlugin manages registration and removal of the mouse-wheel and keyboard listeners, as well as updates to the interface detector.

When the plugin starts, the listeners are registered and the detection and modifier states are initialized. The detector is updated on each client tick while the plugin is running.

When the plugin stops, the listeners are unregistered and their states are reset, allowing normal RuneLite behavior to resume.
