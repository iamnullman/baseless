package dev.nullman.baseless;

import com.google.gson.annotations.SerializedName;

public enum Look {
    /** As mixed as vanilla, but by a secret. */
    @SerializedName("natural") NATURAL("natural"),
    /** Nothing is turned or moved. */
    @SerializedName("same") SAME("same"),
    @SerializedName("off") OFF("off");

    private final String key;

    Look(String key) {
        this.key = "baseless.look." + key;
    }

    public String key() {
        return key;
    }
}
