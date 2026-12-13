package com.shipovskijkorp.ic2modernadapter.energy.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** EU display formatting with engineering prefixes and locale-independent decimal digits.
 * Compatibility name retained; implementation replaced with standard decimal arithmetic.
 * See COMPLIANCE.md, source and asset provenance, for the previous formatter's reference-code match.
 */
public final class OriginalEnergyFormat {
    private static final String[] LARGE_PREFIXES = {"", "k", "M", "G", "T", "P", "E", "Z", "Y"};
    private static final String[] SMALL_PREFIXES = {"", "m", "\u00b5", "n", "p", "f", "a", "z", "y"};

    private OriginalEnergyFormat() {}

    public static String item(double stored, double capacity) {
        return toSiString(stored, 3) + "/" + toSiString(capacity, 3) + " EU";
    }

    public static String gauge(double stored, double capacity) {
        return toSiString(stored, 4) + "/" + toSiString(capacity, 4) + " ";
    }

    public static String toSiString(double value, int digits) {
        if (!Double.isFinite(value)) {
            return Double.isNaN(value) ? "NaN " : value < 0 ? "-\u221e " : "\u221e ";
        }
        if (value == 0) return "0 ";
        BigDecimal magnitude = BigDecimal.valueOf(Math.abs(value)).stripTrailingZeros();
        int exponent = magnitude.precision() - magnitude.scale() - 1;
        int group = Math.floorDiv(exponent, 3);
        BigDecimal scaled = magnitude.scaleByPowerOfTen(-3 * group);
        int integralDigits = Math.max(1, scaled.precision() - scaled.scale());
        // Do not change the selected prefix when rounding crosses a group boundary.
        int fractionalDigits = Math.max(0, Math.min(340, digits - integralDigits));
        BigDecimal rounded = scaled.setScale(fractionalDigits, RoundingMode.HALF_UP).stripTrailingZeros();
        return (value < 0 ? "-" : "") + rounded.toPlainString() + " " + prefix(group);
    }

    private static String prefix(int group) {
        if (group >= 0 && group < LARGE_PREFIXES.length) return LARGE_PREFIXES[group];
        if (group < 0 && -group < SMALL_PREFIXES.length) return SMALL_PREFIXES[-group];
        return "E" + 3 * group;
    }
}
