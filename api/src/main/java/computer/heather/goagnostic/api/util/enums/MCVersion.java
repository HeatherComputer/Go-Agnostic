package computer.heather.goagnostic.api.util.enums;

/**
 * Minecraft versions represented by Go!Agnostic targets. These identify the target version,
 * not necessarily the exact patch version of Minecraft running the mod.
 */
public enum MCVersion {
    //I really wish I didn't need the v, but this makes doing checks against it easier
    /** Minecraft 1.7.10. */
    v1_7_10,
    /** Minecraft 1.12. */
    v1_12,
    /** Minecraft 1.16. */
    v1_16,
    /** Minecraft 1.18. */
    v1_18,
    /** Minecraft 1.19. */
    v1_19,
    /** Minecraft 1.19.2. */
    v1_19_2,
    /** Minecraft 1.20. */
    v1_20,
    /** Minecraft 1.21. */
    v1_21;

    /**
     * @return the version as a string without the leading v, with dots rather than underscores (e.g. <code>1.7.10</code>).
     */
    public String getCanonicalName() {
        //Might need more refining in future, but hopefully not
        return this.name().replace("v", "")
            .replace("_", ".");
    }

    /**
     * @return the canonical version name, as returned by {@link #getCanonicalName()}.
     */
    @Override 
    public String toString() {
        return getCanonicalName();
    }

}
