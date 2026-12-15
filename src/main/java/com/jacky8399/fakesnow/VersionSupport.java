package com.jacky8399.fakesnow;

import org.jetbrains.annotations.Nullable;

/** Picks the packet listener for the running server version. */
public final class VersionSupport {
    private VersionSupport() {
    }

    public static final String SUPPORTED_VERSIONS = "Supported: 1.16.2 - 1.21.11 and 26.1 - 26.4 (Paper).";

    private static final String PACKAGE = "com.jacky8399.fakesnow.";

    /**
     * @param bukkitVersion e.g. {@code 1.20.4-R0.1-SNAPSHOT} or {@code 26.3.build.273-stable}
     * @return the fully qualified listener class name, or null if unsupported
     */
    @Nullable
    public static String findListener(String bukkitVersion) {
        int[] v = parse(bukkitVersion);
        if (v == null)
            return null;
        int major = v[0], minor = v[1], patch = v[2];
        if (major == 1) {
            switch (minor) {
                case 16:
                    return patch >= 2 ? legacy() : null; // biome IDs became registry based in 1.16.2
                case 17:
                    return legacy();
                case 18:
                    return patch <= 1 ? nms("v1_18_R1") : nms("v1_18_R2");
                case 19:
                    if (patch <= 2) return nms("v1_19_R1");
                    return patch == 3 ? nms("v1_19_R2") : nms("v1_19_R3");
                case 20:
                    if (patch <= 1) return nms("v1_20_R1");
                    if (patch == 2) return nms("v1_20_2_R1");
                    if (patch <= 4) return nms("v1_20_3_R1");
                    return nms("v1_20_5_R1");
                case 21:
                    if (patch <= 1) return nms("v1_21_1_R1");
                    if (patch <= 3) return nms("v1_21_3_R1");
                    if (patch == 4) return nms("v1_21_4_R1");
                    if (patch == 5) return nms("v1_21_5_R1");
                    if (patch <= 8) return nms("v1_21_8_R1");
                    if (patch <= 10) return nms("v1_21_10_R1");
                    if (patch == 11) return nms("v1_21_11_R1");
                    return null;
                default:
                    return null;
            }
        } else if (major == 26) {
            switch (minor) {
                case 1: return nms("v26_1");
                case 2: return nms("v26_2");
                case 3: return nms("v26_3");
                case 4: return nms("v26_4");
                default: return null;
            }
        }
        return null;
    }

    private static String legacy() {
        return PACKAGE + "legacy.PacketListener_Legacy";
    }

    private static String nms(String module) {
        return PACKAGE + module + ".PacketListener_" + module;
    }

    /** Parses the leading {@code major.minor[.patch]} of a version string. */
    @Nullable
    static int[] parse(String version) {
        int[] out = new int[3];
        int part = 0, value = 0;
        boolean digits = false;
        for (int i = 0; i < version.length() && part < 3; i++) {
            char c = version.charAt(i);
            if (c >= '0' && c <= '9') {
                value = value * 10 + (c - '0');
                digits = true;
            } else if (c == '.' && digits) {
                out[part++] = value;
                value = 0;
                digits = false;
            } else {
                break;
            }
        }
        if (digits && part < 3)
            out[part++] = value;
        return part >= 2 ? out : null;
    }
}
