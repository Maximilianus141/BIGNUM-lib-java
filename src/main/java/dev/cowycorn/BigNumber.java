package dev.cowycorn;

/**
 * BigNumber - A scientific notation number system for incremental games.
 * Represents numbers as mantissa × 10^exponent.
 * Can handle numbers up to 10^(Double.MAX_VALUE) with reasonable precision.
 */
public class BigNumber implements Comparable<BigNumber> {
    
    // Core representation
    private double mantissa;  // Always normalized to [1, 10) or 0
    private long exponent;    // Power of 10
    
    // Constants
    public static final BigNumber ZERO = new BigNumber(0, 0);
    public static final BigNumber ONE = new BigNumber(1, 0);
    public static final BigNumber TEN = new BigNumber(1, 1);
    
    // Constructors
    
    public BigNumber(double mantissa, long exponent) {
        this.mantissa = mantissa;
        this.exponent = exponent;
        normalize();
    }
    
    public BigNumber(double value) {
        if (value == 0) {
            this.mantissa = 0;
            this.exponent = 0;
        }else if (value == Double.POSITIVE_INFINITY) {
            throw new ArithmeticException("How tf did this number get so large?????");
        }else {
            this.exponent = (long) Math.floor(Math.log10(Math.abs(value)));
            this.mantissa = value / Math.pow(10, this.exponent);
        }
        normalize();
    }
    
    public BigNumber(long value) {
        this((double) value);
    }
    
    public BigNumber(String value) {
        BigNumber parsed = parse(value);
        this.mantissa = parsed.mantissa;
        this.exponent = parsed.exponent;
    }
    
    // Copy constructor
    public BigNumber(BigNumber other) {
        this.mantissa = other.mantissa;
        this.exponent = other.exponent;
    }
    
    /**
     * Normalizes the number so mantissa is in range [1, 10) or exactly 0
     */
    private void normalize() {
        if (mantissa == 0) {
            exponent = 0;
            return;
        }
        
        if (Double.isInfinite(mantissa) || Double.isNaN(mantissa)) {
            mantissa = 0;
            exponent = 0;
            return;
        }
        
        // Get the magnitude adjustment needed
        int adjustment = (int) Math.floor(Math.log10(Math.abs(mantissa)));
        
        if (adjustment != 0) {
            mantissa /= Math.pow(10, adjustment);
            exponent += adjustment;
        }
        
        // Handle edge cases where mantissa might still be >= 10 or < 1
        while (Math.abs(mantissa) >= 10) {
            mantissa /= 10;
            exponent++;
        }
        
        while (Math.abs(mantissa) < 1 && mantissa != 0) {
            mantissa *= 10;
            exponent--;
        }
    }
    
    // ============ ARITHMETIC OPERATIONS ============
    
    /**
     * Addition: this + other
     */
    public BigNumber add(BigNumber other) {
        if (this.mantissa == 0) return new BigNumber(other);
        if (other.mantissa == 0) return new BigNumber(this);
        
        // If exponents differ by more than 17, the smaller number is negligible
        long expDiff = this.exponent - other.exponent;
        if (expDiff > 17) return new BigNumber(this);
        if (expDiff < -17) return new BigNumber(other);

        //reverse the expDiff
        expDiff = -expDiff;


        // Align exponents and add
        if (this.exponent > other.exponent) {
            double alignedMantissa = other.mantissa * Math.pow(10, expDiff);
            return new BigNumber(this.mantissa + alignedMantissa, this.exponent);
        } else {
            double alignedMantissa = this.mantissa * Math.pow(10, -expDiff);
            return new BigNumber(alignedMantissa + other.mantissa, other.exponent);
        }
    }
    
    /**
     * Subtraction: this - other
     */
    public BigNumber subtract(BigNumber other) {
        return this.add(other.negate());
    }
    
    /**
     * Multiplication: this × other
     */
    public BigNumber multiply(BigNumber other) {
        if (this.mantissa == 0 || other.mantissa == 0) {
            return ZERO;
        }
        
        return new BigNumber(
            this.mantissa * other.mantissa,
            this.exponent + other.exponent
        );
    }
    
    /**
     * Division: this ÷ other
     */
    public BigNumber divide(BigNumber other) {
        if (other.mantissa == 0) {
            throw new ArithmeticException("Division by zero");
        }
        if (this.mantissa == 0) {
            return ZERO;
        }
        
        return new BigNumber(
            this.mantissa / other.mantissa,
            this.exponent - other.exponent
        );
    }
    
    /**
     * Power: this ^ exponent
     */
    public BigNumber pow(double power) {
        if (this.mantissa == 0) {
            if (power == 0) return ONE;
            return ZERO;
        }
        
        // Use logarithms: (m × 10^e)^p = m^p × 10^(e×p)
        double newMantissa = Math.pow(this.mantissa, power);
        long newExponent = (long) (this.exponent * power);
        
        return new BigNumber(newMantissa, newExponent);
    }
    
    /**
     * Square root
     */
    public BigNumber sqrt() {
        return pow(0.5);
    }
    
    /**
     * Absolute value
     */
    public BigNumber abs() {
        return new BigNumber(Math.abs(this.mantissa), this.exponent);
    }
    
    /**
     * Negation: -this
     */
    public BigNumber negate() {
        return new BigNumber(-this.mantissa, this.exponent);
    }
    
    /**
     * Floor function
     */
    public BigNumber floor() {
        if (exponent < 0) return ZERO;
        if (exponent >= 15) return new BigNumber(this); // Already effectively an integer
        
        double value = toDouble();
        return new BigNumber(Math.floor(value));
    }
    
    /**
     * Ceiling function
     */
    public BigNumber ceil() {
        if (exponent < 0) {
            return mantissa > 0 ? ONE : ZERO;
        }
        if (exponent >= 15) return new BigNumber(this);
        
        double value = toDouble();
        return new BigNumber(Math.ceil(value));
    }
    
    /**
     * Modulo operation: this % other
     */
    public BigNumber mod(BigNumber other) {
        if (this.exponent > 15 || other.exponent > 15) {
            // For very large numbers, modulo doesn't make much sense
            return ZERO;
        }
        
        double thisValue = this.toDouble();
        double otherValue = other.toDouble();
        return new BigNumber(thisValue % otherValue);
    }
    
    // ============ COMPARISON OPERATIONS ============
    
    @Override
    public int compareTo(BigNumber other) {
        if (this.mantissa == 0 && other.mantissa == 0) return 0;
        if (this.mantissa == 0) return other.mantissa > 0 ? -1 : 1;
        if (other.mantissa == 0) return this.mantissa > 0 ? 1 : -1;
        
        // Compare signs
        boolean thisPositive = this.mantissa > 0;
        boolean otherPositive = other.mantissa > 0;
        
        if (thisPositive != otherPositive) {
            return thisPositive ? 1 : -1;
        }
        
        // Same sign, compare magnitudes
        if (this.exponent != other.exponent) {
            int expComparison = Long.compare(this.exponent, other.exponent);
            return thisPositive ? expComparison : -expComparison;
        }
        
        // Same exponent, compare mantissas
        return Double.compare(this.mantissa, other.mantissa);
    }
    
    public boolean lessThan(BigNumber other) {
        return compareTo(other) < 0;
    }
    
    public boolean lessThanOrEqual(BigNumber other) {
        return compareTo(other) <= 0;
    }
    
    public boolean greaterThan(BigNumber other) {
        return compareTo(other) > 0;
    }
    
    public boolean greaterThanOrEqual(BigNumber other) {
        return compareTo(other) >= 0;
    }
    
    public boolean equals(BigNumber other) {
        if (other == null) return false;
        return this.mantissa == other.mantissa && this.exponent == other.exponent;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BigNumber)) return false;
        return equals((BigNumber) obj);
    }
    
    @Override
    public int hashCode() {
        long bits = Double.doubleToLongBits(mantissa);
        return (int)(bits ^ (bits >>> 32) ^ exponent);
    }
    
    // ============ UTILITY METHODS ============
    
    /**
     * Returns the maximum of two BigNumbers
     */
    public static BigNumber max(BigNumber a, BigNumber b) {
        return a.compareTo(b) >= 0 ? a : b;
    }
    
    /**
     * Returns the minimum of two BigNumbers
     */
    public static BigNumber min(BigNumber a, BigNumber b) {
        return a.compareTo(b) <= 0 ? a : b;
    }
    
    /**
     * Clamps this number between min and max
     */
    public BigNumber clamp(BigNumber min, BigNumber max) {
        if (this.lessThan(min)) return min;
        if (this.greaterThan(max)) return max;
        return this;
    }
    
    /**
     * Check if this number is zero
     */
    public boolean isZero() {
        return mantissa == 0;
    }
    
    /**
     * Check if this number is positive
     */
    public boolean isPositive() {
        return mantissa > 0;
    }
    
    /**
     * Check if this number is negative
     */
    public boolean isNegative() {
        return mantissa < 0;
    }
    
    // ============ CONVERSION METHODS ============
    
    /**
     * Convert to double (may lose precision or overflow)
     */
    public double toDouble() {
        if (mantissa == 0) return 0;
        if (exponent > 308) return mantissa > 0 ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        if (exponent < -308) return 0;
        
        return mantissa * Math.pow(10, exponent);
    }
    
    /**
     * Convert to long (truncates, may overflow)
     */
    public long toLong() {
        return (long) toDouble();
    }
    
    /**
     * Convert to int (truncates, may overflow)
     */
    public int toInt() {
        return (int) toDouble();
    }
    
    /**
     * Get the order of magnitude (exponent)
     */
    public long getExponent() {
        return exponent;
    }
    
    /**
     * Get the mantissa
     */
    public double getMantissa() {
        return mantissa;
    }
    
    // ============ STRING OPERATIONS ============
    
    /**
     * Scientific notation: "1.23e45"
     */
    public String toScientific() {
        if (mantissa == 0) return "0";
        return String.format("%.2fe%d", mantissa, exponent);
    }
    
    /**
     * Engineering notation (exponent is multiple of 3): "123e42"
     */
    public String toEngineering() {
        if (mantissa == 0) return "0";
        
        long engExponent = (exponent / 3) * 3;
        double engMantissa = mantissa * Math.pow(10, exponent - engExponent);
        
        return String.format("%.2fe%d", engMantissa, engExponent);
    }
    
    /**
     * Standard toString - uses plain notation for small numbers, scientific for large
     */
    @Override
    public String toString() {
        if (mantissa == 0) return "0";
        if (exponent < -6 || exponent > 15) {
            return toScientific();
        }
        
        double value = toDouble();
        if (Math.abs(value) < 1000) {
            return String.format("%.2f", value);
        }
        return String.format("%.0f", value);
    }
    
    /**
     * Serialize to a string that can be parsed back
     */
    public String serialize() {
        return mantissa + "e" + exponent;
    }
    
    /**
     * Parse from serialized string
     */
    public static BigNumber parse(String str) {
        if (str == null || str.isEmpty()) {
            return ZERO;
        }
        
        str = str.trim().toLowerCase();
        
        if (str.equals("0")) {
            return ZERO;
        }
        
        // Handle scientific notation: "1.5e10" or "1.5e+10"
        if (str.contains("e")) {
            String[] parts = str.split("e");
            if (parts.length != 2) {
                throw new NumberFormatException("Invalid format: " + str);
            }
            
            double mantissa = Double.parseDouble(parts[0]);
            long exponent = Long.parseLong(parts[1]);
            return new BigNumber(mantissa, exponent);
        }
        
        // Plain number
        return new BigNumber(Double.parseDouble(str));
    }
    
    /**
     * Create a copy of this BigNumber
     */
    public BigNumber copy() {
        return new BigNumber(this);
    }
}
