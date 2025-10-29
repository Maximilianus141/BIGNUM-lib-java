package dev.cowycorn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for NumberFormatter class
 */
@DisplayName("NumberFormatter Tests")
class NumberFormatterTest {
    
    private NumberFormatter formatter;
    
    @BeforeEach
    void setUp() {
        formatter = new NumberFormatter();
    }
    
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {
        
        @Test
        @DisplayName("Default constructor uses STANDARD notation with 2 decimals")
        void testDefaultConstructor() {
            NumberFormatter f = new NumberFormatter();
            assertEquals(NumberFormatter.NotationStyle.STANDARD, f.getStyle());
            assertEquals(2, f.getDecimalPlaces());
        }
        
        @Test
        @DisplayName("Constructor with style")
        void testConstructorWithStyle() {
            NumberFormatter f = new NumberFormatter(NumberFormatter.NotationStyle.SCIENTIFIC);
            assertEquals(NumberFormatter.NotationStyle.SCIENTIFIC, f.getStyle());
        }
        
        @Test
        @DisplayName("Constructor with style and decimal places")
        void testConstructorWithStyleAndDecimals() {
            NumberFormatter f = new NumberFormatter(NumberFormatter.NotationStyle.ENGINEERING, 3);
            assertEquals(NumberFormatter.NotationStyle.ENGINEERING, f.getStyle());
            assertEquals(3, f.getDecimalPlaces());
        }
    }
    
    @Nested
    @DisplayName("Standard Notation Tests")
    class StandardNotationTests {
        
        @Test
        @DisplayName("Format small numbers in plain format")
        void testSmallNumbers() {
            BigNumber num = new BigNumber(500);
            String result = formatter.format(num);
            assertTrue(result.contains("500"));
        }
        
        @Test
        @DisplayName("Format thousands with K suffix")
        void testThousands() {
            BigNumber num = new BigNumber(1500);
            String result = formatter.format(num);
            assertTrue(result.contains("1.5"));
            assertTrue(result.contains("K"));
        }
        
        @Test
        @DisplayName("Format millions with M suffix")
        void testMillions() {
            BigNumber num = new BigNumber(2.5, 6);
            String result = formatter.format(num);
            assertTrue(result.contains("2.5"));
            assertTrue(result.contains("M"));
        }
        
        @Test
        @DisplayName("Format billions with B suffix")
        void testBillions() {
            BigNumber num = new BigNumber(3.75, 9);
            String result = formatter.format(num);
            assertTrue(result.contains("3.75"));
            assertTrue(result.contains("B"));
        }
        
        @Test
        @DisplayName("Format trillions with T suffix")
        void testTrillions() {
            BigNumber num = new BigNumber(5.2, 12);
            String result = formatter.format(num);
            assertTrue(result.contains("5.2"));
            assertTrue(result.contains("T"));
        }
        
        @Test
        @DisplayName("Format zero")
        void testZero() {
            BigNumber num = BigNumber.ZERO;
            String result = formatter.format(num);
            assertEquals("0", result);
        }
        
        @Test
        @DisplayName("Format very large numbers falls back to scientific")
        void testVeryLargeNumbers() {
            BigNumber num = new BigNumber(1, 200);
            String result = formatter.format(num);
            assertTrue(result.contains("e"));
        }
    }
    
    @Nested
    @DisplayName("Scientific Notation Tests")
    class ScientificNotationTests {
        
        @BeforeEach
        void setupScientific() {
            formatter.setStyle(NumberFormatter.NotationStyle.SCIENTIFIC);
        }
        
        @Test
        @DisplayName("Format in scientific notation")
        void testScientificFormat() {
            BigNumber num = new BigNumber(1.5, 6);
            String result = formatter.format(num);
            assertTrue(result.contains("1.5"));
            assertTrue(result.contains("e6"));
        }
        
        @Test
        @DisplayName("Format zero in scientific notation")
        void testScientificZero() {
            BigNumber num = BigNumber.ZERO;
            String result = formatter.format(num);
            assertEquals("0", result);
        }
    }
    
    @Nested
    @DisplayName("Engineering Notation Tests")
    class EngineeringNotationTests {
        
        @BeforeEach
        void setupEngineering() {
            formatter.setStyle(NumberFormatter.NotationStyle.ENGINEERING);
        }
        
        @Test
        @DisplayName("Exponent is multiple of 3")
        void testEngineeringExponent() {
            BigNumber num = new BigNumber(1.5, 7); // 1.5e7 = 15e6
            String result = formatter.format(num);
            assertTrue(result.contains("e6") || result.contains("15"));
        }
    }
    
    @Nested
    @DisplayName("Logarithmic Notation Tests")
    class LogarithmicNotationTests {
        
        @BeforeEach
        void setupLogarithmic() {
            formatter.setStyle(NumberFormatter.NotationStyle.LOGARITHMIC);
        }
        
        @Test
        @DisplayName("Format in logarithmic notation")
        void testLogarithmicFormat() {
            BigNumber num = new BigNumber(1, 6);
            String result = formatter.format(num);
            assertTrue(result.contains("e"));
        }
        
        @Test
        @DisplayName("Zero in logarithmic notation")
        void testLogarithmicZero() {
            BigNumber num = BigNumber.ZERO;
            String result = formatter.format(num);
            assertEquals("0", result);
        }
    }
    
    @Nested
    @DisplayName("Mixed Notation Tests")
    class MixedNotationTests {
        
        @BeforeEach
        void setupMixed() {
            formatter.setStyle(NumberFormatter.NotationStyle.MIXED);
        }
        
        @Test
        @DisplayName("Small numbers use standard notation")
        void testMixedSmall() {
            BigNumber num = new BigNumber(1.5, 6); // 1.5M
            String result = formatter.format(num);
            assertTrue(result.contains("M"));
        }
        
        @Test
        @DisplayName("Large numbers use scientific notation")
        void testMixedLarge() {
            BigNumber num = new BigNumber(1.5, 10); // Very large
            String result = formatter.format(num);
            assertTrue(result.contains("e"));
        }
    }
    
    @Nested
    @DisplayName("Special Format Tests")
    class SpecialFormatTests {
        
        @Test
        @DisplayName("Format rate with /s suffix")
        void testFormatRate() {
            BigNumber rate = new BigNumber(15.5);
            String result = formatter.formatRate(rate);
            assertTrue(result.contains("15.5"));
            assertTrue(result.contains("/s"));
        }
        
        @Test
        @DisplayName("Format percentage")
        void testFormatPercent() {
            BigNumber percent = new BigNumber(0.75);
            String result = formatter.formatPercent(percent);
            assertTrue(result.contains("75"));
            assertTrue(result.contains("%"));
        }
        
        @Test
        @DisplayName("Format time in seconds")
        void testFormatTimeSeconds() {
            BigNumber time = new BigNumber(45);
            String result = formatter.formatTime(time);
            assertTrue(result.contains("45s"));
        }
        
        @Test
        @DisplayName("Format time in minutes")
        void testFormatTimeMinutes() {
            BigNumber time = new BigNumber(125); // 2m 5s
            String result = formatter.formatTime(time);
            assertTrue(result.contains("2m"));
            assertTrue(result.contains("5s"));
        }
        
        @Test
        @DisplayName("Format time in hours")
        void testFormatTimeHours() {
            BigNumber time = new BigNumber(3665); // 1h 1m
            String result = formatter.formatTime(time);
            assertTrue(result.contains("1h"));
            assertTrue(result.contains("1m"));
        }
        
        @Test
        @DisplayName("Format time in days")
        void testFormatTimeDays() {
            BigNumber time = new BigNumber(90000); // 1d 1h
            String result = formatter.formatTime(time);
            assertTrue(result.contains("d"));
        }
        
        @Test
        @DisplayName("Format delta with plus sign")
        void testFormatDeltaPositive() {
            BigNumber delta = new BigNumber(100);
            String result = formatter.formatDelta(delta);
            assertTrue(result.startsWith("+"));
        }
        
        @Test
        @DisplayName("Format delta negative")
        void testFormatDeltaNegative() {
            BigNumber delta = new BigNumber(-100);
            String result = formatter.formatDelta(delta);
            assertTrue(result.startsWith("-") || result.contains("-"));
        }
        
        @Test
        @DisplayName("Format compact")
        void testFormatCompact() {
            BigNumber num = new BigNumber(1500);
            String result = formatter.formatCompact(num);
            assertTrue(result.contains("1.5K") || result.contains("1.5") && result.contains("K"));
        }
        
        @Test
        @DisplayName("Format with explicit suffix")
        void testFormatWithSuffix() {
            BigNumber num = new BigNumber(100);
            String result = formatter.formatWithSuffix(num, " coins");
            assertTrue(result.contains("100"));
            assertTrue(result.contains("coins"));
        }
    }
    
    @Nested
    @DisplayName("Decimal Places Tests")
    class DecimalPlacesTests {
        
        @Test
        @DisplayName("Set decimal places to 0")
        void testZeroDecimals() {
            formatter.setDecimalPlaces(0);
            BigNumber num = new BigNumber(1234.567);
            String result = formatter.format(num);
            assertFalse(result.contains("."));
        }
        
        @Test
        @DisplayName("Set decimal places to 3")
        void testThreeDecimals() {
            formatter.setDecimalPlaces(3);
            BigNumber num = new BigNumber(1.5, 6);
            String result = formatter.format(num);
            // Should show up to 3 decimal places
            assertTrue(result.contains("1.5"));
        }
        
        @Test
        @DisplayName("Negative decimal places clamps to 0")
        void testNegativeDecimals() {
            formatter.setDecimalPlaces(-5);
            assertEquals(0, formatter.getDecimalPlaces());
        }
    }
    
    @Nested
    @DisplayName("Style Setter Tests")
    class StyleSetterTests {
        
        @Test
        @DisplayName("Change style dynamically")
        void testChangeStyle() {
            formatter.setStyle(NumberFormatter.NotationStyle.SCIENTIFIC);
            assertEquals(NumberFormatter.NotationStyle.SCIENTIFIC, formatter.getStyle());
            
            formatter.setStyle(NumberFormatter.NotationStyle.ENGINEERING);
            assertEquals(NumberFormatter.NotationStyle.ENGINEERING, formatter.getStyle());
        }
    }
    
    @Nested
    @DisplayName("Magnitude Description Tests")
    class MagnitudeTests {
        
        @Test
        @DisplayName("Get magnitude description for thousands")
        void testMagnitudeThousands() {
            BigNumber num = new BigNumber(5000);
            String desc = formatter.getMagnitudeDescription(num);
            assertEquals("thousands", desc);
        }
        
        @Test
        @DisplayName("Get magnitude description for millions")
        void testMagnitudeMillions() {
            BigNumber num = new BigNumber(1, 6);
            String desc = formatter.getMagnitudeDescription(num);
            assertEquals("millions", desc);
        }
        
        @Test
        @DisplayName("Get magnitude description for billions")
        void testMagnitudeBillions() {
            BigNumber num = new BigNumber(1, 9);
            String desc = formatter.getMagnitudeDescription(num);
            assertEquals("billions", desc);
        }
        
        @Test
        @DisplayName("Get magnitude description for very large")
        void testMagnitudeVeryLarge() {
            BigNumber num = new BigNumber(1, 100);
            String desc = formatter.getMagnitudeDescription(num);
            assertEquals("extremely large", desc);
        }
    }
    
    @Nested
    @DisplayName("Static Convenience Methods")
    class StaticMethodTests {
        
        @Test
        @DisplayName("Quick format uses default settings")
        void testQuickFormat() {
            BigNumber num = new BigNumber(1500);
            String result = NumberFormatter.quickFormat(num);
            assertNotNull(result);
            assertTrue(result.contains("K") || result.contains("1500"));
        }
        
        @Test
        @DisplayName("Quick format scientific")
        void testQuickFormatScientific() {
            BigNumber num = new BigNumber(1.5, 6);
            String result = NumberFormatter.quickFormatScientific(num);
            assertTrue(result.contains("e"));
        }
    }
}
