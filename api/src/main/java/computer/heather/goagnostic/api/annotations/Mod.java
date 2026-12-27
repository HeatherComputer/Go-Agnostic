package computer.heather.goagnostic.api.annotations;

import java.lang.annotation.Target;

import computer.heather.goagnostic.api.util.enums.MCVersion;
import computer.heather.goagnostic.api.util.enums.Modloader;

import java.lang.annotation.ElementType;

/**
 * Declare the mod's metadata and build targets. Use this on exactly one class extending
 * {@link computer.heather.goagnostic.api.baseclasses.GoAgnosticMod}.
 * The class must provide a public constructor accepting two Strings (mod name and ID) followed by a
 * {@link computer.heather.goagnostic.api.baseclasses.GoAgnosticMod.Logger}.
 */
@Target(ElementType.TYPE)
public @interface Mod {
    

    /**
     * @return the mod ID, which must meet the requirements of all selected targets.
     */
    String modid();
    /**
     * @return the display name of the mod.
     */
    String modName();
    /**
     * @return the mod version. This may differ from the Gradle project's version.
     */
    String version();
    /**
     * @return the mod group, following Java package naming conventions as it's used in generated classes and modloader metadata.
     */
    String group();
    /**
     * @return the mod authors, or an empty array if unspecified.
     */
    String[] authors() default {};
    /**
     * @return the mod description, or an empty string if unspecified.
     */
    String description() default "";
    /**
     * @return the mod licence. Defaults to ARR (All Rights Reserved).
     */
    String license() default "ARR";

    /**
     * @return the concrete targets to generate a mod jar for, or sentinel selectors for groups of targets.
     *         {@link Target#ALL} must be used on its own. Loader-specific sentinel selectors may be combined
     *         with each other, but sentinel selectors cannot be combined with concrete targets.
     */
    Target[] targets();
    


    /**
     * Minecraft and modloader combinations to build for.
     * Sentinel values select groups of concrete targets at build time and are never used as runtime targets.
     */
    public static enum Target {

        /**
         * Select all concrete build targets. Cannot be combined with any other target.
         */
        ALL,
        /**
         * Select all Fabric build targets.
         */
        FABRIC_ALL,
        /**
         * Select all Forge build targets.
         */
        FORGE_ALL,
        /**
         * Select all NeoForge build targets.
         */
        NEO_ALL,

        /**
         * NeoForge 1.21, including 1.21.1.
         */
        NEO_1_21,

        
        /**
         * Forge 1.20, including 1.20.1 and 1.20.2.
         */
        FORGE_1_20,
        /**
         * Forge 1.19.2. Uses a separate template from {@link #FORGE_1_19} due to changes to Minecraft's chat API.
         */
        FORGE_1_19_2,
        /**
         * Forge 1.19.
         */
        FORGE_1_19,
        /**
         * Forge 1.18, including 1.18.2.
         */
        FORGE_1_18,
        /**
         * Forge 1.16.
         */
        FORGE_1_16,
        /**
         * Forge 1.12.
         */
        FORGE_1_12,
        /**
         * Forge 1.7.10.
         */
        FORGE_1_7_10,

        /**
         * Fabric 1.18, including 1.18.2.
         */
        FABRIC_1_18;

        /**
         * Internal! Not intended for use by mod authors.
         * @return the name used to locate this target's implementation.
         * @throws IllegalArgumentException if this is a sentinel target selector.
         */
        public String getImplName() {
            switch (this) {

                case NEO_1_21:
                    return "neoforge-1.21";

                case FORGE_1_20:
                    return "forge-1.20";
                case FORGE_1_19_2:
                    return "forge-1.19.2";
                case FORGE_1_19:
                    return "forge-1.19";
                case FORGE_1_18:
                    return "forge-1.18";
                case FORGE_1_16:
                    return "forge-1.16";
                case FORGE_1_12:
                    return "forge-1.12";
                case FORGE_1_7_10:
                    return "forge-1.7.10";

                case FABRIC_1_18:
                    return "fabric-1.18";

                default:
                    throw new IllegalArgumentException("Unknown target: " + this);
                    
            }
        }

        /**
         * Internal! Not intended for use by mod authors.
         * @return the paths of metadata templates to generate for this target.
         * @throws IllegalArgumentException if this is a sentinel target selector.
         */
        public String[] getModTextTemplatePaths() {
            switch (this) {

                case NEO_1_21:
                    return new String[]{"META-INF/neoforge.mods.toml"};

                case FORGE_1_20:
                case FORGE_1_19_2:
                case FORGE_1_19:
                case FORGE_1_18:
                case FORGE_1_16:
                    return new String[]{"META-INF/mods.toml", "pack.mcmeta"};
                case FORGE_1_12:
                case FORGE_1_7_10:
                    return new String[]{"mcmod.info"};

                case FABRIC_1_18:
                    return new String[]{"fabric.mod.json", "goagnosticmodid.mixins.json"};

                default:
                    throw new IllegalArgumentException("Unknown target: " + this);
                    
            }
        }

        /**
         * Internal! Not intended for use by mod authors.
         * @return the additional implementation classes required by this target, or an empty array if none are required.
         */
        public String[] getExtraClasses() {
            switch (this) {
                case FORGE_1_12: 
                case FORGE_1_7_10: return new String[]{"/util/GACommandBase"};

                case FABRIC_1_18: return new String[]{"/mixin/ServerChatMixin"};
                default : return new String[] {};
            }
        }

        /**
         * Internal! Not intended for use by mod authors.
         * Check whether this is a build-target selector rather than a concrete target.
         * @return whether this is a sentinel target selector.
         */
        public boolean isSentinel() {
            switch(this) {
                case ALL:
                case FABRIC_ALL:
                case FORGE_ALL:
                case NEO_ALL: return true;
                default: return false;
            }
        }


        /**
         * @return the Minecraft version represented by this target.
         * @throws IllegalArgumentException if this is a sentinel target selector.
         */
        public MCVersion getMCVersion() {
            switch (this) {
                case NEO_1_21:
                    return MCVersion.v1_21;
                case FORGE_1_20:
                    return MCVersion.v1_20;
                case FORGE_1_19_2:
                    return MCVersion.v1_19_2;
                case FORGE_1_19:
                    return MCVersion.v1_19;
                case FORGE_1_18:
                    return MCVersion.v1_18;
                case FORGE_1_16:
                    return MCVersion.v1_16;
                case FORGE_1_12:
                    return MCVersion.v1_12;
                case FORGE_1_7_10:
                    return MCVersion.v1_7_10;

                case FABRIC_1_18:
                    return MCVersion.v1_18;

                default:
                    throw new IllegalArgumentException("Unknown target: " + this);
            }
        }

        /**
         * @return the modloader represented by this target.
         * @throws IllegalArgumentException if this is a sentinel target selector.
         */
        public Modloader getModloader() {
            switch (this) {
                case NEO_1_21:
                    return Modloader.NEOFORGE;
                
                case FORGE_1_20:
                case FORGE_1_19_2:
                case FORGE_1_19:
                case FORGE_1_18:
                case FORGE_1_16:
                case FORGE_1_12:
                case FORGE_1_7_10:
                    return Modloader.FORGE;

                case FABRIC_1_18:
                    return Modloader.FABRIC;

                default:
                    throw new IllegalArgumentException("Unknown target: " + this);
            }
        }
    }


}   
