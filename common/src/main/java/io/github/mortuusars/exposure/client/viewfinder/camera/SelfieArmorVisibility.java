package io.github.mortuusars.exposure.client.viewfinder.camera;

public enum SelfieArmorVisibility {
    SHOW_ALL,
    HIDE_HELMET,
    HIDE_ALL;

    private static final SelfieArmorVisibility[] VALUES = values();

    public SelfieArmorVisibility cycle() {
        return VALUES[(this.ordinal() + 1) % VALUES.length];
    }
}
