package dev.cowycorn;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for GameMath utility class
 */
@DisplayName("GameMath Tests")
class GameMathTest {
    
    @Nested
    @DisplayName("Geometric Series Cost Tests")
    class GeometricSeriesTests {
        
        @Test
        @DisplayName("Calculate cost for single item")
        void testSingleItem() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.geometricSeriesCost(baseCost, growthRate, 0, 1);
            assertEquals(100, cost.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Calculate cost for multiple items")
        void testMultipleItems() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.geometricSeriesCost(baseCost, growthRate, 0, 5);
            assertTrue(cost.greaterThan(new BigNumber(500)));
        }
        
        @Test
        @DisplayName("Cost with existing owned items")
        void testWithOwnedItems() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.geometricSeriesCost(baseCost, growthRate, 10, 1);
            assertTrue(cost.greaterThan(baseCost));
        }
        
        @Test
        @DisplayName("Zero items returns zero cost")
        void testZeroItems() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.geometricSeriesCost(baseCost, growthRate, 0, 0);
            assertTrue(cost.isZero());
        }
    }
    
    @Nested
    @DisplayName("Next Geometric Cost Tests")
    class NextGeometricCostTests {
        
        @Test
        @DisplayName("Calculate next cost at level 0")
        void testNextCostLevelZero() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.nextGeometricCost(baseCost, growthRate, 0);
            assertEquals(100, cost.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Calculate next cost at level 10")
        void testNextCostLevel10() {
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            BigNumber cost = GameMath.nextGeometricCost(baseCost, growthRate, 10);
            assertTrue(cost.greaterThan(baseCost));
        }
    }
    
    @Nested
    @DisplayName("Max Affordable Tests")
    class MaxAffordableTests {
        
        @Test
        @DisplayName("Can afford one item")
        void testAffordOne() {
            BigNumber resources = new BigNumber(150);
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            int count = GameMath.maxAffordable(resources, baseCost, growthRate, 0);
            assertEquals(1, count);
        }
        
        @Test
        @DisplayName("Cannot afford any items")
        void testAffordNone() {
            BigNumber resources = new BigNumber(50);
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            int count = GameMath.maxAffordable(resources, baseCost, growthRate, 0);
            assertEquals(0, count);
        }
        
        @Test
        @DisplayName("Can afford multiple items")
        void testAffordMultiple() {
            BigNumber resources = new BigNumber(1000);
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            int count = GameMath.maxAffordable(resources, baseCost, growthRate, 0);
            assertTrue(count > 1);
        }
    }
    
    @Nested
    @DisplayName("Time To Reach Tests")
    class TimeToReachTests {
        
        @Test
        @DisplayName("Already at target returns zero")
        void testAlreadyAtTarget() {
            BigNumber current = new BigNumber(1000);
            BigNumber target = new BigNumber(500);
            BigNumber rate = new BigNumber(10);
            
            BigNumber time = GameMath.timeToReach(current, target, rate);
            assertTrue(time.isZero());
        }
        
        @Test
        @DisplayName("Calculate time to reach target")
        void testTimeCalculation() {
            BigNumber current = new BigNumber(100);
            BigNumber target = new BigNumber(200);
            BigNumber rate = new BigNumber(10);
            
            BigNumber time = GameMath.timeToReach(current, target, rate);
            assertEquals(10, time.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Zero rate returns infinity")
        void testZeroRate() {
            BigNumber current = new BigNumber(100);
            BigNumber target = new BigNumber(200);
            BigNumber rate = BigNumber.ZERO;

            assertThrows(ArithmeticException.class, () -> {BigNumber time = GameMath.timeToReach(current, target, rate);});
        }
        
        @Test
        @DisplayName("Negative rate returns infinity")
        void testNegativeRate() {
            BigNumber current = new BigNumber(100);
            BigNumber target = new BigNumber(200);
            BigNumber rate = new BigNumber(-10);

            assertThrows(ArithmeticException.class, () -> {BigNumber time = GameMath.timeToReach(current, target, rate);});
        }
    }
    
    @Nested
    @DisplayName("Percentage Tests")
    class PercentageTests {
        
        @Test
        @DisplayName("Apply 50% increase")
        void testPercentIncrease() {
            BigNumber value = new BigNumber(100);
            BigNumber result = GameMath.applyPercentIncrease(value, 50);
            assertEquals(150, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Apply 25% decrease")
        void testPercentDecrease() {
            BigNumber value = new BigNumber(100);
            BigNumber result = GameMath.applyPercentDecrease(value, 25);
            assertEquals(75, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Apply 0% increase")
        void testZeroPercentIncrease() {
            BigNumber value = new BigNumber(100);
            BigNumber result = GameMath.applyPercentIncrease(value, 0);
            assertEquals(100, result.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Compound Growth Tests")
    class CompoundGrowthTests {
        
        @Test
        @DisplayName("Compound growth with 5% rate over 10 periods")
        void testCompoundGrowth() {
            BigNumber initial = new BigNumber(1000);
            BigNumber result = GameMath.compoundGrowth(initial, 0.05, 10);
            assertTrue(result.greaterThan(initial));
            assertEquals(1628.89, result.toDouble(), 1);
        }
        
        @Test
        @DisplayName("Compound growth with zero periods")
        void testCompoundGrowthZeroPeriods() {
            BigNumber initial = new BigNumber(1000);
            BigNumber result = GameMath.compoundGrowth(initial, 0.05, 0);
            assertEquals(1000, result.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Soft Cap Tests")
    class SoftCapTests {
        
        @Test
        @DisplayName("Value below soft cap is unchanged")
        void testBelowSoftCap() {
            BigNumber value = new BigNumber(50);
            BigNumber softCapStart = new BigNumber(100);
            BigNumber result = GameMath.softCap(value, softCapStart, 2.0);
            assertEquals(50, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Value above soft cap is reduced")
        void testAboveSoftCap() {
            BigNumber value = new BigNumber(200);
            BigNumber softCapStart = new BigNumber(100);
            BigNumber result = GameMath.softCap(value, softCapStart, 2.0);
            assertTrue(result.lessThan(value));
            assertTrue(result.greaterThan(softCapStart));
        }
    }
    
    @Nested
    @DisplayName("Prestige Formula Tests")
    class PrestigeTests {
        
        @Test
        @DisplayName("Prestige sqrt formula")
        void testPrestigeSqrt() {
            BigNumber spent = new BigNumber(1000000);
            BigNumber prestige = GameMath.prestigeSqrtFormula(spent);
            assertEquals(1000, prestige.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Prestige linear formula")
        void testPrestigeLinear() {
            BigNumber spent = new BigNumber(1000000);
            BigNumber divisor = new BigNumber(1000);
            BigNumber prestige = GameMath.prestigeLinearFormula(spent, divisor);
            assertEquals(1000, prestige.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Prestige from zero spent returns zero")
        void testPrestigeZero() {
            BigNumber spent = BigNumber.ZERO;
            BigNumber prestige = GameMath.prestigeSqrtFormula(spent);
            assertTrue(prestige.isZero());
        }
    }
    
    @Nested
    @DisplayName("Cumulative Production Tests")
    class CumulativeProductionTests {
        
        @Test
        @DisplayName("Calculate production over time")
        void testCumulativeProduction() {
            BigNumber baseRate = new BigNumber(10);
            BigNumber multiplier = new BigNumber(2);
            double seconds = 5;
            
            BigNumber total = GameMath.cumulativeProduction(baseRate, multiplier, seconds);
            assertEquals(100, total.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Zero time returns zero production")
        void testZeroTime() {
            BigNumber baseRate = new BigNumber(10);
            BigNumber multiplier = new BigNumber(2);
            double seconds = 0;
            
            BigNumber total = GameMath.cumulativeProduction(baseRate, multiplier, seconds);
            assertTrue(total.isZero());
        }
    }
    
    @Nested
    @DisplayName("Interpolation Tests")
    class InterpolationTests {
        
        @Test
        @DisplayName("Lerp at t=0 returns start")
        void testLerpStart() {
            BigNumber start = new BigNumber(100);
            BigNumber end = new BigNumber(200);
            BigNumber result = GameMath.lerp(start, end, 0.0);
            assertEquals(100, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Lerp at t=1 returns end")
        void testLerpEnd() {
            BigNumber start = new BigNumber(100);
            BigNumber end = new BigNumber(200);
            BigNumber result = GameMath.lerp(start, end, 1.0);
            assertEquals(200, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Lerp at t=0.5 returns midpoint")
        void testLerpMidpoint() {
            BigNumber start = new BigNumber(100);
            BigNumber end = new BigNumber(200);
            BigNumber result = GameMath.lerp(start, end, 0.5);
            assertEquals(150, result.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Lerp clamps t values")
        void testLerpClamping() {
            BigNumber start = new BigNumber(100);
            BigNumber end = new BigNumber(200);
            
            BigNumber resultOver = GameMath.lerp(start, end, 1.5);
            assertEquals(200, resultOver.toDouble(), 0.01);
            
            BigNumber resultUnder = GameMath.lerp(start, end, -0.5);
            assertEquals(100, resultUnder.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Exponential Decay Tests")
    class ExponentialDecayTests {
        
        @Test
        @DisplayName("Decay reduces value over time")
        void testDecay() {
            BigNumber initial = new BigNumber(100);
            BigNumber result = GameMath.exponentialDecay(initial, 0.1, 5);
            assertTrue(result.lessThan(initial));
        }
        
        @Test
        @DisplayName("Zero time returns initial value")
        void testDecayZeroTime() {
            BigNumber initial = new BigNumber(100);
            BigNumber result = GameMath.exponentialDecay(initial, 0.1, 0);
            assertEquals(100, result.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Level/XP System Tests")
    class LevelXPTests {
        
        @Test
        @DisplayName("Calculate level from XP")
        void testCalculateLevel() {
            BigNumber xp = new BigNumber(10000);
            BigNumber baseXP = new BigNumber(100);
            int level = GameMath.calculateLevel(xp, baseXP);
            assertEquals(10, level);
        }
        
        @Test
        @DisplayName("Zero XP returns level 0")
        void testZeroXP() {
            BigNumber xp = BigNumber.ZERO;
            BigNumber baseXP = new BigNumber(100);
            int level = GameMath.calculateLevel(xp, baseXP);
            assertEquals(0, level);
        }
        
        @Test
        @DisplayName("Calculate XP for specific level")
        void testXPForLevel() {
            int level = 10;
            BigNumber baseXP = new BigNumber(100);
            BigNumber xp = GameMath.xpForLevel(level, baseXP);
            assertEquals(10000, xp.toDouble(), 0.01);
        }
    }
    
    @Nested
    @DisplayName("Diminishing Returns Tests")
    class DiminishingReturnsTests {
        
        @Test
        @DisplayName("Diminishing returns approaches 1")
        void testDiminishingReturns() {
            BigNumber value = new BigNumber(1000);
            BigNumber constant = new BigNumber(100);
            BigNumber result = GameMath.diminishingReturns(value, constant);
            assertTrue(result.lessThan(BigNumber.ONE));
            assertTrue(result.greaterThan(BigNumber.ZERO));
        }
        
        @Test
        @DisplayName("Zero value returns zero")
        void testDiminishingReturnsZero() {
            BigNumber value = BigNumber.ZERO;
            BigNumber constant = new BigNumber(100);
            BigNumber result = GameMath.diminishingReturns(value, constant);
            assertTrue(result.isZero());
        }
    }
    
    @Nested
    @DisplayName("Optimal Purchase Tests")
    class OptimalPurchaseTests {
        
        @Test
        @DisplayName("Calculate optimal bulk purchase")
        void testOptimalBulkPurchase() {
            BigNumber resources = new BigNumber(1000);
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            int count = GameMath.optimalBulkPurchase(resources, baseCost, growthRate, 0, 0.8);
            assertTrue(count > 0);
        }
        
        @Test
        @DisplayName("Zero budget returns zero purchases")
        void testOptimalPurchaseZeroBudget() {
            BigNumber resources = new BigNumber(1000);
            BigNumber baseCost = new BigNumber(100);
            BigNumber growthRate = new BigNumber(1.15);
            
            int count = GameMath.optimalBulkPurchase(resources, baseCost, growthRate, 0, 0.0);
            assertEquals(0, count);
        }
    }
    
    @Nested
    @DisplayName("Break Even Time Tests")
    class BreakEvenTests {
        
        @Test
        @DisplayName("Calculate break even time")
        void testBreakEvenTime() {
            BigNumber cost = new BigNumber(1000);
            BigNumber productionIncrease = new BigNumber(10);
            
            BigNumber time = GameMath.breakEvenTime(cost, productionIncrease);
            assertEquals(100, time.toDouble(), 0.01);
        }
        
        @Test
        @DisplayName("Zero production returns infinity")
        void testBreakEvenZeroProduction() {
            BigNumber cost = new BigNumber(1000);
            BigNumber productionIncrease = BigNumber.ZERO;


            assertThrows(ArithmeticException.class, () -> {BigNumber time = GameMath.breakEvenTime(cost, productionIncrease);});

        }
        
        @Test
        @DisplayName("Negative production returns infinity")
        void testBreakEvenNegativeProduction() {
            BigNumber cost = new BigNumber(1000);
            BigNumber productionIncrease = new BigNumber(-10);

            assertThrows(ArithmeticException.class, () -> {BigNumber time = GameMath.breakEvenTime(cost, productionIncrease);});
        }
    }
}
