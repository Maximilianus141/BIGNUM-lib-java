package dev.cowycorn;

/**
 * NumberFormatter - Formats BigNumbers for display in game UI.
 * Supports multiple notation systems commonly used in incremental games.
 */
public class NumberFormatter {
    
    // Standard short scale suffixes (US/modern British)
    private static final String[] STANDARD_SUFFIXES = {
        "", "K", "M", "B", "T", // 10^0, 10^3, 10^6, 10^9, 10^12
        "Qa", "Qi", "Sx", "Sp", "Oc", "No", // 10^15, 10^18, 10^21, 10^24, 10^27, 10^30
        "Dc", "UDc", "DDc", "TDc", "QaDc", "QiDc", "SxDc", "SpDc", "OcDc", "NoDc", // 10^33-10^60
        "Vg", "UVg", "DVg", "TVg", "QaVg", "QiVg", "SxVg", "SpVg", "OcVg", "NoVg", // 10^63-10^90
        "Tg", "UTg", "DTg", "TTg", "QaTg", "QiTg", "SxTg", "SpTg", "OcTg", "NoTg", // 10^93-10^120
        "Qag", "UQag", "DQag", "TQag" // 10^123-10^135
    };
    
    // Extended suffixes for truly massive numbers
    private static final String[] EXTENDED_SUFFIXES = {
        "", "K", "M", "B", "T",
        "Qa", "Qi", "Sx", "Sp", "Oc", "No", "Dc",
        // Continue pattern indefinitely
        "UnDc", "DoDc", "TrDc", "QuaDc", "QuiDc",
        "SeDc", "SepDc", "OctDc", "NovDc", "Vg"
    };
    
    // Formatting styles
    public enum NotationStyle {
        STANDARD,       // 1.23M
        SCIENTIFIC,     // 1.23e6
        ENGINEERING,    // 1.23e6
        LOGARITHMIC,    // e6.09
        MIXED          // Standard for < 1e9, scientific for larger
    }
    
    private NotationStyle style;
    private int decimalPlaces;
    
    public NumberFormatter() {
        this(NotationStyle.STANDARD, 2);
    }
    
    public NumberFormatter(NotationStyle style) {
        this(style, 2);
    }
    
    public NumberFormatter(NotationStyle style, int decimalPlaces) {
        this.style = style;
        this.decimalPlaces = decimalPlaces;
    }
    
    /**
     * Format a BigNumber for display
     */
    public String format(BigNumber number) {
        if (number.isZero()) {
            return "0";
        }
        
        switch (style) {
            case STANDARD:
                return formatStandard(number);
            case SCIENTIFIC:
                return formatScientific(number);
            case ENGINEERING:
                return formatEngineering(number);
            case LOGARITHMIC:
                return formatLogarithmic(number);
            case MIXED:
                return formatMixed(number);
            default:
                return formatStandard(number);
        }
    }
    
    /**
     * Standard notation with suffixes (1.23M, 4.56B, etc.)
     */
    private String formatStandard(BigNumber number) {
        long exp = number.getExponent();
        double mantissa = number.getMantissa();
        
        // For small numbers, use plain formatting
        if (exp < 3) {
            double value = number.toDouble();
            if (Math.abs(value) < 1000) {
                return formatDecimal(value, decimalPlaces);
            }
        }
        
        // Determine suffix index (every 3 powers of 10)
        int suffixIndex = (int)(exp / 3);
        
        if (suffixIndex >= STANDARD_SUFFIXES.length) {
            // Fall back to scientific notation for extremely large numbers
            return formatScientific(number);
        }
        
        // Calculate displayed mantissa
        int exponentRemainder = (int)(exp % 3);
        double displayMantissa = mantissa * Math.pow(10, exponentRemainder);
        
        String suffix = STANDARD_SUFFIXES[suffixIndex];
        return formatDecimal(displayMantissa, decimalPlaces) + suffix;
    }
    
    /**
     * Scientific notation (1.23e6)
     */
    private String formatScientific(BigNumber number) {
        double mantissa = number.getMantissa();
        long exponent = number.getExponent();
        
        return formatDecimal(mantissa, decimalPlaces) + "e" + exponent;
    }
    
    /**
     * Engineering notation (123.45e3, 1.23e6, etc.)
     * Exponent is always a multiple of 3
     */
    private String formatEngineering(BigNumber number) {
        long exp = number.getExponent();
        double mantissa = number.getMantissa();
        
        // Round exponent down to nearest multiple of 3
        long engExponent = (exp / 3) * 3;
        double engMantissa = mantissa * Math.pow(10, exp - engExponent);
        
        return formatDecimal(engMantissa, decimalPlaces) + "e" + engExponent;
    }
    
    /**
     * Logarithmic notation (e6.09 means 10^6.09)
     */
    private String formatLogarithmic(BigNumber number) {
        if (number.isZero()) return "0";
        
        // Calculate log10 of the number
        double log = number.getExponent() + Math.log10(Math.abs(number.getMantissa()));
        
        String sign = number.isNegative() ? "-" : "";
        return sign + "e" + formatDecimal(log, decimalPlaces);
    }
    
    /**
     * Mixed notation: standard for smaller numbers, scientific for very large
     */
    private String formatMixed(BigNumber number) {
        if (number.getExponent() < 9) { // Less than 1 billion
            return formatStandard(number);
        } else {
            return formatScientific(number);
        }
    }
    
    /**
     * Format a double with specified decimal places
     */
    private String formatDecimal(double value, int decimals) {
        if (decimals == 0) {
            return String.format("%.0f", value);
        }
        
        String formatted = String.format("%." + decimals + "f", value);
        
        // Remove trailing zeros after decimal point
        if (formatted.contains(".")) {
            formatted = formatted.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        
        return formatted;
    }
    
    /**
     * Format with explicit suffix override
     */
    public String formatWithSuffix(BigNumber number, String suffix) {
        double value = number.toDouble();
        return formatDecimal(value, decimalPlaces) + suffix;
    }
    
    /**
     * Format as a percentage
     */
    public String formatPercent(BigNumber number) {
        double percent = number.toDouble() * 100;
        return formatDecimal(percent, decimalPlaces) + "%";
    }
    
    /**
     * Format time duration in seconds as readable string
     */
    public String formatTime(BigNumber seconds) {
        long totalSeconds = seconds.toLong();
        
        if (totalSeconds < 60) {
            return totalSeconds + "s";
        } else if (totalSeconds < 3600) {
            long mins = totalSeconds / 60;
            long secs = totalSeconds % 60;
            return String.format("%dm %ds", mins, secs);
        } else if (totalSeconds < 86400) {
            long hours = totalSeconds / 3600;
            long mins = (totalSeconds % 3600) / 60;
            return String.format("%dh %dm", hours, mins);
        } else {
            long days = totalSeconds / 86400;
            long hours = (totalSeconds % 86400) / 3600;
            return String.format("%dd %dh", days, hours);
        }
    }
    
    /**
     * Format as "+X" or "-X" for deltas
     */
    public String formatDelta(BigNumber number) {
        String formatted = format(number);
        if (number.isPositive()) {
            return "+" + formatted;
        }
        return formatted;
    }
    
    /**
     * Format per second rate
     */
    public String formatRate(BigNumber rate) {
        return format(rate) + "/s";
    }
    
    /**
     * Compact format - uses minimal characters
     */
    public String formatCompact(BigNumber number) {
        if (number.getExponent() < 3) {
            return String.format("%.0f", number.toDouble());
        }
        
        long exp = number.getExponent();
        int suffixIndex = (int)(exp / 3);
        
        if (suffixIndex < STANDARD_SUFFIXES.length) {
            int exponentRemainder = (int)(exp % 3);
            double displayMantissa = number.getMantissa() * Math.pow(10, exponentRemainder);
            return String.format("%.1f", displayMantissa) + STANDARD_SUFFIXES[suffixIndex];
        }
        
        return formatScientific(number);
    }
    
    /**
     * Get a readable description of the magnitude
     */
    public String getMagnitudeDescription(BigNumber number) {
        long exp = number.getExponent();
        
        if (exp < 3) return "ones";
        if (exp < 6) return "thousands";
        if (exp < 9) return "millions";
        if (exp < 12) return "billions";
        if (exp < 15) return "trillions";
        if (exp < 18) return "quadrillions";
        if (exp < 21) return "quintillions";
        if (exp < 24) return "sextillions";
        if (exp < 27) return "septillions";
        if (exp < 30) return "octillions";
        
        return "extremely large";
    }
    
    // Setters for dynamic configuration
    
    public void setStyle(NotationStyle style) {
        this.style = style;
    }
    
    public void setDecimalPlaces(int decimalPlaces) {
        this.decimalPlaces = Math.max(0, decimalPlaces);
    }
    
    public NotationStyle getStyle() {
        return style;
    }
    
    public int getDecimalPlaces() {
        return decimalPlaces;
    }
    
    // Static convenience methods
    
    public static String quickFormat(BigNumber number) {
        return new NumberFormatter().format(number);
    }
    
    public static String quickFormatScientific(BigNumber number) {
        return new NumberFormatter(NotationStyle.SCIENTIFIC).format(number);
    }
}
