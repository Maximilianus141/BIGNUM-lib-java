package dev.cowycorn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive JUnit 5 tests for BigNumber class
 */
@DisplayName("BigNumber Tests")
class BigNumberTest {
    
    private BigNumber zero;
    private BigNumber one;
    private BigNumber ten;
    private BigNumber hundred;
    private BigNumber thousand;
    
    @BeforeEach
    void setUp() {
        zero = BigNumber.ZERO;
        one = BigNumber.ONE;
        ten = new BigNumber(10);
        hundred = new BigNumber(100);
        thousand = new BigNumber(1000);
    }
    
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {
        
        @Test
        @DisplayName("Should create BigNumber from double")
        void testDoubleConstructor() {
            BigNumber num = new BigNumber(1234.56);
            assertEquals(1234.56, num.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Should create BigNumber from long")
        void testLongConstructor() {
            BigNumber num = new BigNumber(1000000L);
            assertEquals(1000000, num.toLong());
        }
        
        @Test
        @DisplayName("Should create BigNumber from mantissa and exponent")
        void testMantissaExponentConstructor() {
            BigNumber num = new BigNumber(1.5, 6); // 1.5e6
            assertEquals(1500000, num.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Should create BigNumber from string")
        void testStringConstructor() {
            BigNumber num = new BigNumber("1.5e10");
            assertEquals(1.5e10, num.toDouble(), 1);
        }
        
        @Test
        @DisplayName("Should normalize mantissa to range [1, 10)")
        void testNormalization() {
            BigNumber num = new BigNumber(150, 0);
            assertTrue(num.getMantissa() >= 1.0 && num.getMantissa() < 10.0);
            assertEquals(150, num.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Should handle zero correctly")
        void testZero() {
            BigNumber num = new BigNumber(0);
            assertEquals(0, num.getMantissa());
            assertEquals(0, num.getExponent());
            assertTrue(num.isZero());
        }
    }
    
    @Nested
    @DisplayName("Arithmetic Operations")
    class ArithmeticTests {
        
        @Test
        @DisplayName("Addition: 100 + 50 = 150")
        void testAddition() {
            BigNumber result = hundred.add(new BigNumber(50));
            assertEquals(150, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Addition with zero")
        void testAdditionWithZero() {
            BigNumber result = hundred.add(zero);
            assertEquals(100, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Addition with large exponent difference")
        void testAdditionLargeExponentDiff() {
            BigNumber large = new BigNumber(1, 100);
            BigNumber small = new BigNumber(1);
            BigNumber result = large.add(small);
            // Small number should be negligible
            assertEquals(large.toDouble(), result.toDouble(), 1e90);
        }
        
        @Test
        @DisplayName("Subtraction: 100 - 30 = 70")
        void testSubtraction() {
            BigNumber result = hundred.subtract(new BigNumber(30));
            assertEquals(70, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Multiplication: 10 × 5 = 50")
        void testMultiplication() {
            BigNumber result = ten.multiply(new BigNumber(5));
            assertEquals(50, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Multiplication by zero")
        void testMultiplicationByZero() {
            BigNumber result = hundred.multiply(zero);
            assertTrue(result.isZero());
        }
        
        @Test
        @DisplayName("Multiplication of large numbers")
        void testMultiplicationLarge() {
            BigNumber a = new BigNumber(1, 50);
            BigNumber b = new BigNumber(1, 60);
            BigNumber result = a.multiply(b);
            assertEquals(110, result.getExponent());
        }
        
        @Test
        @DisplayName("Division: 100 ÷ 4 = 25")
        void testDivision() {
            BigNumber result = hundred.divide(new BigNumber(4));
            assertEquals(25, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Division by zero throws exception")
        void testDivisionByZero() {
            assertThrows(ArithmeticException.class, () -> hundred.divide(zero));
        }
        
        @Test
        @DisplayName("Power: 10^3 = 1000")
        void testPower() {
            BigNumber result = ten.pow(3);
            assertEquals(1000, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Power with fractional exponent")
        void testFractionalPower() {
            BigNumber result = hundred.pow(0.5); // sqrt(100)
            assertEquals(10, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Square root: sqrt(100) = 10")
        void testSquareRoot() {
            BigNumber result = hundred.sqrt();
            assertEquals(10, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Square root of large number")
        void testSquareRootLarge() {
            BigNumber large = new BigNumber(1, 100);
            BigNumber result = large.sqrt();
            assertEquals(50, result.getExponent());
        }
        
        @Test
        @DisplayName("Absolute value of positive")
        void testAbsPositive() {
            BigNumber result = hundred.abs();
            assertEquals(100, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Absolute value of negative")
        void testAbsNegative() {
            BigNumber negative = new BigNumber(-100);
            BigNumber result = negative.abs();
            assertEquals(100, result.toDouble(), 0.01);
            assertTrue(result.isPositive());
        }
        
        @Test
        @DisplayName("Negation: -(100) = -100")
        void testNegate() {
            BigNumber result = hundred.negate();
            assertEquals(-100, result.toDouble(), 0.01);
            assertTrue(result.isNegative());
        }
        
        @Test
        @DisplayName("Floor of 123.45")
        void testFloor() {
            BigNumber num = new BigNumber(123.45);
            BigNumber result = num.floor();
            assertEquals(123, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Ceiling of 123.45")
        void testCeiling() {
            BigNumber num = new BigNumber(123.45);
            BigNumber result = num.ceil();
            assertEquals(124, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Modulo: 100 % 30 = 10")
        void testModulo() {
            BigNumber result = hundred.mod(new BigNumber(30));
            assertEquals(10, result.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Comparison Operations")
    class ComparisonTests {
        
        @Test
        @DisplayName("Less than comparison")
        void testLessThan() {
            assertTrue(ten.lessThan(hundred));
            assertFalse(hundred.lessThan(ten));
            assertFalse(ten.lessThan(ten));
        }
        
        @Test
        @DisplayName("Less than or equal comparison")
        void testLessThanOrEqual() {
            assertTrue(ten.lessThanOrEqual(hundred));
            assertTrue(ten.lessThanOrEqual(ten));
            assertFalse(hundred.lessThanOrEqual(ten));
        }
        
        @Test
        @DisplayName("Greater than comparison")
        void testGreaterThan() {
            assertTrue(hundred.greaterThan(ten));
            assertFalse(ten.greaterThan(hundred));
            assertFalse(ten.greaterThan(ten));
        }
        
        @Test
        @DisplayName("Greater than or equal comparison")
        void testGreaterThanOrEqual() {
            assertTrue(hundred.greaterThanOrEqual(ten));
            assertTrue(ten.greaterThanOrEqual(ten));
            assertFalse(ten.greaterThanOrEqual(hundred));
        }
        
        @Test
        @DisplayName("Equals comparison")
        void testEquals() {
            BigNumber ten2 = new BigNumber(10);
            assertTrue(ten.equals(ten2));
            assertFalse(ten.equals(hundred));
        }
        
        @Test
        @DisplayName("Equals with null")
        void testEqualsNull() {
            assertFalse(ten.equals(null));
        }
        
        @Test
        @DisplayName("compareTo returns correct values")
        void testCompareTo() {
            assertTrue(ten.compareTo(hundred) < 0);
            assertTrue(hundred.compareTo(ten) > 0);
            assertEquals(0, ten.compareTo(new BigNumber(10)));
        }
        
        @Test
        @DisplayName("Comparison with negative numbers")
        void testComparisonNegative() {
            BigNumber negative = new BigNumber(-100);
            assertTrue(negative.lessThan(zero));
            assertTrue(zero.greaterThan(negative));
            assertTrue(negative.lessThan(ten));
        }
        
        @Test
        @DisplayName("Max function")
        void testMax() {
            BigNumber result = BigNumber.max(ten, hundred);
            assertEquals(hundred, result);
        }
        
        @Test
        @DisplayName("Min function")
        void testMin() {
            BigNumber result = BigNumber.min(ten, hundred);
            assertEquals(ten, result);
        }
        
        @Test
        @DisplayName("Clamp within range")
        void testClampWithin() {
            BigNumber value = new BigNumber(50);
            BigNumber result = value.clamp(ten, hundred);
            assertEquals(50, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Clamp below minimum")
        void testClampBelowMin() {
            BigNumber value = new BigNumber(5);
            BigNumber result = value.clamp(ten, hundred);
            assertEquals(ten, result);
        }
        
        @Test
        @DisplayName("Clamp above maximum")
        void testClampAboveMax() {
            BigNumber value = new BigNumber(500);
            BigNumber result = value.clamp(ten, hundred);
            assertEquals(hundred, result);
        }
    }
    
    @Nested
    @DisplayName("Type Checking")
    class TypeCheckTests {
        
        @Test
        @DisplayName("isZero returns true for zero")
        void testIsZero() {
            assertTrue(zero.isZero());
            assertFalse(one.isZero());
        }
        
        @Test
        @DisplayName("isPositive returns true for positive numbers")
        void testIsPositive() {
            assertTrue(hundred.isPositive());
            assertFalse(zero.isPositive());
            assertFalse(new BigNumber(-10).isPositive());
        }
        
        @Test
        @DisplayName("isNegative returns true for negative numbers")
        void testIsNegative() {
            assertTrue(new BigNumber(-10).isNegative());
            assertFalse(zero.isNegative());
            assertFalse(hundred.isNegative());
        }
    }
    
    @Nested
    @DisplayName("Conversion Methods")
    class ConversionTests {
        
        @Test
        @DisplayName("toDouble conversion")
        void testToDouble() {
            BigNumber num = new BigNumber(123.45);
            assertEquals(123.45, num.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("toLong conversion")
        void testToLong() {
            BigNumber num = new BigNumber(12345);
            assertEquals(12345L, num.toLong());
        }
        
        @Test
        @DisplayName("toInt conversion")
        void testToInt() {
            BigNumber num = new BigNumber(12345);
            assertEquals(12345, num.toInt());
        }
        
        @Test
        @DisplayName("getExponent returns correct value")
        void testGetExponent() {
            BigNumber num = new BigNumber(1, 50);
            assertEquals(50, num.getExponent());
        }
        
        @Test
        @DisplayName("getMantissa returns correct value")
        void testGetMantissa() {
            BigNumber num = new BigNumber(1.5, 6);
            assertEquals(1.5, num.getMantissa(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("String Operations")
    class StringTests {
        
        @Test
        @DisplayName("toScientific returns proper notation")
        void testToScientific() {
            BigNumber num = new BigNumber(1.5, 6);
            assertTrue(num.toScientific().contains("1.5"));
            assertTrue(num.toScientific().contains("e6"));
        }
        
        @Test
        @DisplayName("toString returns readable format for small numbers")
        void testToStringSmall() {
            BigNumber num = new BigNumber(123.45);
            String str = num.toString();
            assertTrue(str.contains("123"));
        }
        
        @Test
        @DisplayName("toString returns scientific for large numbers")
        void testToStringLarge() {
            BigNumber num = new BigNumber(1, 100);
            String str = num.toString();
            assertTrue(str.contains("e"));
        }
        
        @Test
        @DisplayName("serialize and parse round trip")
        void testSerializeParseRoundTrip() {
            BigNumber original = new BigNumber(1.23, 45);
            String serialized = original.serialize();
            BigNumber parsed = BigNumber.parse(serialized);
            assertEquals(original, parsed);
        }
        
        @Test
        @DisplayName("parse handles various formats")
        void testParseFormats() {
            assertEquals(100, BigNumber.parse("100").toDouble(), 0.01);
            assertEquals(1.5e10, BigNumber.parse("1.5e10").toDouble(), 1);
            assertEquals(0, BigNumber.parse("0").toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("parse handles empty string")
        void testParseEmpty() {
            BigNumber result = BigNumber.parse("");
            assertTrue(result.isZero());
        }
        
        @Test
        @DisplayName("parse invalid format throws exception")
        void testParseInvalid() {
            assertThrows(NumberFormatException.class, () -> BigNumber.parse("invalid"));
        }
    }
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {
        
        @Test
        @DisplayName("Very large number operations")
        void testVeryLargeNumbers() {
            BigNumber huge1 = new BigNumber(1, 1000);
            BigNumber huge2 = new BigNumber(1, 1000);
            BigNumber result = huge1.add(huge2);
            assertFalse(result.isZero());
            assertTrue(result.getExponent() >= 1000);
        }
        
        @Test
        @DisplayName("Very small number operations")
        void testVerySmallNumbers() {
            BigNumber tiny = new BigNumber(1, -100);
            assertFalse(tiny.isZero());
            assertEquals(-100, tiny.getExponent());
        }
        
        @Test
        @DisplayName("Operations preserving immutability")
        void testImmutability() {
            BigNumber original = new BigNumber(100);
            BigNumber result = original.add(new BigNumber(50));
            assertEquals(100, original.toDouble(), 0.01);
            assertEquals(150, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Copy constructor creates independent copy")
        void testCopyConstructor() {
            BigNumber original = new BigNumber(100);
            BigNumber copy = new BigNumber(original);
            assertEquals(original, copy);
            assertNotSame(original, copy);
        }
        
        @Test
        @DisplayName("hashCode consistency with equals")
        void testHashCodeConsistency() {
            BigNumber a = new BigNumber(100);
            BigNumber b = new BigNumber(100);
            assertTrue(a.equals(b));
            assertEquals(a.hashCode(), b.hashCode());
        }
        
        @Test
        @DisplayName("Constants are properly initialized")
        void testConstants() {
            assertNotNull(BigNumber.ZERO);
            assertNotNull(BigNumber.ONE);
            assertNotNull(BigNumber.TEN);
            assertEquals(0, BigNumber.ZERO.toDouble(), 0.01);
            assertEquals(1, BigNumber.ONE.toDouble(), 0.01);
            assertEquals(10, BigNumber.TEN.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Game Scenario Tests")
    class GameScenarioTests {
        
        @Test
        @DisplayName("Resource accumulation over time")
        void testResourceAccumulation() {
            BigNumber resources = new BigNumber(1000);
            BigNumber rate = new BigNumber(15.5);
            BigNumber deltaTime = new BigNumber(10);
            
            BigNumber earned = rate.multiply(deltaTime);
            resources = resources.add(earned);
            
            assertEquals(1155, resources.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Can afford purchase check")
        void testAffordability() {
            BigNumber gold = new BigNumber(1000);
            BigNumber price = new BigNumber(800);
            assertTrue(gold.greaterThanOrEqual(price));
            
            gold = gold.subtract(price);
            assertEquals(200, gold.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Exponential cost scaling")
        void testExponentialScaling() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber multiplier = new BigNumber(1.15);
            int owned = 10;
            
            BigNumber currentCost = baseCost.multiply(multiplier.pow(owned));
            assertTrue(currentCost.greaterThan(baseCost));
        }
        
        @Test
        @DisplayName("Prestige currency calculation")
        void testPrestigeCalculation() {
            BigNumber totalSpent = new BigNumber(1000000);
            BigNumber prestige = totalSpent.sqrt().floor();
            assertEquals(1000, prestige.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Production multiplier application")
        void testMultiplierApplication() {
            BigNumber baseProduction = new BigNumber(100);
            BigNumber multiplier = new BigNumber(2.5);
            BigNumber boosted = baseProduction.multiply(multiplier);
            assertEquals(250, boosted.toDouble(), 0.01);
        }
    }
}
