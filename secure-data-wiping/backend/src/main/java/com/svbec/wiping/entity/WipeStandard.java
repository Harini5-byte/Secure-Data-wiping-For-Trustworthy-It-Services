package com.svbec.wiping.entity;

/**
 * Supported data sanitization standards.
 * NIST_800_88_CLEAR / PURGE follow NIST SP 800-88 Rev.1 guidelines for media sanitization.
 * DOD_5220_22_M implements the legacy 3-pass US DoD overwrite pattern.
 * SINGLE_PASS_ZERO is a fast single overwrite pass, included for comparison purposes.
 */
public enum WipeStandard {
    NIST_800_88_CLEAR(1),
    NIST_800_88_PURGE(1),
    DOD_5220_22_M(3),
    SINGLE_PASS_ZERO(1);

    private final int passes;

    WipeStandard(int passes) {
        this.passes = passes;
    }

    public int getPasses() {
        return passes;
    }
}
