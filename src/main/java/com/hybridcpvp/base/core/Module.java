Package com.hybridcpvp.base.core;

/**
 * Base class for every feature module in the hybrid core.
 *
 * <p>A Module knows nothing about <i>how</i> it is driven. In standalone
 * mode {@link ModuleManager} ticks it directly from a Fabric client tick
 * event. When Meteor Client is present, {@code HybridMeteorAddon} wraps it
 * instead and lets Meteor's own module system drive it through its event
 * bus. Either way, the module's own logic — what happens on enable, on
 * disable, and on each tick — never changes and is written exactly once.</p>
 */
public abstract class Module {

    private final String id;
    private final String name;
    private final String description;

    private boolean enabled = false;

    protected Module(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final String getDescription() {
        return description;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    /** Flips the module on/off and fires the matching lifecycle hook. */
    public final void toggle() {
        setEnabled(!enabled);
    }

    /** Sets the enabled state directly, firing a lifecycle hook only on an actual change. */
    public final void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;

        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    /** Called once, the instant this module is turned on. Override as needed. */
    protected void onEnable() {
    }

    /** Called once, the instant this module is turned off. Override as needed. */
    protected void onDisable() {
    }

    /**
     * Called every client tick while this module is enabled.
     *
     * <p>Only invoked by {@link ModuleManager#tick()} in standalone mode.
     * Under Meteor, the addon wrapper's own tick-event handler calls this
     * instead, so the same module is never ticked twice in one frame.</p>
     */
    public void tick() {
    }
}
