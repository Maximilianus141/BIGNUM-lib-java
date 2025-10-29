package dev.cowycorn;

/**
 * GameMath - Utility class for common incremental game calculations
 * using BigNumber. Provides helper methods for typical game mechanics.
 */
public class GameMath {
    
    /**
     * Calculate geometric series cost (for buying multiple generators at once)
     * Formula: baseCost × (ratio^count - 1) / (ratio - 1)
     * 
     * @param baseCost The cost of the first item
     * @param growthRate The multiplier between each purchase (e.g., 1.15 for 15% increase)
     * @param currentOwned How many are already owned
     * @param countToBuy How many to purchase
     * @return Total cost for all purchases
     */
    public static BigNumber geometricSeriesCost(BigNumber baseCost, 
                                                 BigNumber growthRate, 
                                                 int currentOwned, 
                                                 int countToBuy) {
        if (countToBuy <= 0) return BigNumber.ZERO;
        if (countToBuy == 1) {
            return baseCost.multiply(growthRate.pow(currentOwned));
        }
        
        BigNumber firstCost = baseCost.multiply(growthRate.pow(currentOwned));
        BigNumber numerator = growthRate.pow(countToBuy).subtract(BigNumber.ONE);
        BigNumber denominator = growthRate.subtract(BigNumber.ONE);
        
        return firstCost.multiply(numerator.divide(denominator));
    }
    
    /**
     * Calculate the next cost in a geometric progression
     * 
     * @param baseCost Starting cost
     * @param growthRate Multiplier per level
     * @param currentLevel Current level/owned count
     * @return Cost of next purchase
     */
    public static BigNumber nextGeometricCost(BigNumber baseCost, 
                                               BigNumber growthRate, 
                                               int currentLevel) {
        return baseCost.multiply(growthRate.pow(currentLevel));
    }
    
    /**
     * Calculate how many items can be afforded with current resources
     * 
     * @param currentResources Available resources
     * @param baseCost Base cost
     * @param growthRate Cost multiplier
     * @param currentOwned Currently owned count
     * @return Maximum affordable count
     */
    public static int maxAffordable(BigNumber currentResources, 
                                     BigNumber baseCost, 
                                     BigNumber growthRate, 
                                     int currentOwned) {
        if (currentResources.lessThan(nextGeometricCost(baseCost, growthRate, currentOwned))) {
            return 0;
        }
        
        // Binary search for efficiency
        int low = 1;
        int high = 1000; // Reasonable upper bound for single purchase
        int result = 0;
        
        while (low <= high) {
            int mid = (low + high) / 2;
            BigNumber cost = geometricSeriesCost(baseCost, growthRate, currentOwned, mid);
            
            if (cost.lessThanOrEqual(currentResources)) {
                result = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        
        return result;
    }
    
    /**
     * Calculate time to reach a target amount given current amount and rate
     * 
     * @param currentAmount Current resource amount
     * @param targetAmount Target resource amount
     * @param ratePerSecond Production rate per second
     * @return Time in seconds, or POSITIVE_INFINITY if impossible
     */
    public static BigNumber timeToReach(BigNumber currentAmount, 
                                         BigNumber targetAmount, 
                                         BigNumber ratePerSecond) {
        if (currentAmount.greaterThanOrEqual(targetAmount)) {
            return BigNumber.ZERO;
        }
        
        if (ratePerSecond.lessThanOrEqual(BigNumber.ZERO)) {
            return new BigNumber(Double.POSITIVE_INFINITY);
        }
        
        BigNumber needed = targetAmount.subtract(currentAmount);
        return needed.divide(ratePerSecond);
    }
    
    /**
     * Apply a percentage increase to a value
     * 
     * @param value Base value
     * @param percentIncrease Percentage (e.g., 15 for 15%)
     * @return New value after increase
     */
    public static BigNumber applyPercentIncrease(BigNumber value, double percentIncrease) {
        BigNumber multiplier = new BigNumber(1.0 + (percentIncrease / 100.0));
        return value.multiply(multiplier);
    }
    
    /**
     * Apply a percentage decrease to a value
     * 
     * @param value Base value
     * @param percentDecrease Percentage (e.g., 25 for 25%)
     * @return New value after decrease
     */
    public static BigNumber applyPercentDecrease(BigNumber value, double percentDecrease) {
        BigNumber multiplier = new BigNumber(1.0 - (percentDecrease / 100.0));
        return value.multiply(multiplier);
    }
    
    /**
     * Calculate compound growth (like prestige bonuses)
     * Formula: initial × (1 + rate)^time
     * 
     * @param initial Initial value
     * @param growthRate Growth rate per period (e.g., 0.05 for 5%)
     * @param periods Number of periods
     * @return Final value
     */
    public static BigNumber compoundGrowth(BigNumber initial, 
                                            double growthRate, 
                                            int periods) {
        BigNumber multiplier = new BigNumber(1.0 + growthRate);
        return initial.multiply(multiplier.pow(periods));
    }
    
    /**
     * Calculate soft cap using logarithmic scaling
     * Common pattern: as you get higher, gains diminish
     * 
     * @param value Raw value
     * @param softCapStart Where diminishing returns begin
     * @param strength How strong the cap is (higher = stronger)
     * @return Capped value
     */
    public static BigNumber softCap(BigNumber value, 
                                     BigNumber softCapStart, 
                                     double strength) {
        if (value.lessThanOrEqual(softCapStart)) {
            return value;
        }
        
        BigNumber excess = value.subtract(softCapStart);
        double excessDouble = excess.toDouble();
        double k = 1.0 / strength;
        double cappedExcess = k * Math.log1p(excessDouble / k);
        
        return softCapStart.add(new BigNumber(cappedExcess));
    }
    
    /**
     * Calculate square root scaling (common for prestige currency)
     * 
     * @param resourcesSpent Total resources spent this run
     * @return Prestige currency gained
     */
    public static BigNumber prestigeSqrtFormula(BigNumber resourcesSpent) {
        return resourcesSpent.sqrt().floor();
    }
    
    /**
     * Calculate linear scaling prestige
     * 
     * @param resourcesSpent Total resources spent
     * @param divisor How many resources per prestige point
     * @return Prestige currency gained
     */
    public static BigNumber prestigeLinearFormula(BigNumber resourcesSpent, 
                                                   BigNumber divisor) {
        return resourcesSpent.divide(divisor).floor();
    }
    
    /**
     * Calculate cumulative production over time
     * 
     * @param baseRate Production per second
     * @param multiplier Global multiplier
     * @param seconds Time elapsed
     * @return Total produced
     */
    public static BigNumber cumulativeProduction(BigNumber baseRate, 
                                                  BigNumber multiplier, 
                                                  double seconds) {
        return baseRate.multiply(multiplier).multiply(new BigNumber(seconds));
    }
    
    /**
     * Interpolate between two values
     * 
     * @param start Starting value
     * @param end Ending value
     * @param t Interpolation factor (0.0 to 1.0)
     * @return Interpolated value
     */
    public static BigNumber lerp(BigNumber start, BigNumber end, double t) {
        t = Math.max(0.0, Math.min(1.0, t)); // Clamp t
        BigNumber range = end.subtract(start);
        return start.add(range.multiply(new BigNumber(t)));
    }
    
    /**
     * Calculate exponential decay (useful for temporary buffs)
     * 
     * @param initial Initial value
     * @param decayRate Decay rate (e.g., 0.1 for 10% per second)
     * @param time Time elapsed
     * @return Decayed value
     */
    public static BigNumber exponentialDecay(BigNumber initial, 
                                              double decayRate, 
                                              double time) {
        double multiplier = Math.exp(-decayRate * time);
        return initial.multiply(new BigNumber(multiplier));
    }
    
    /**
     * Calculate the level from total XP (common leveling system)
     * Assumes XP required scales linearly: level = sqrt(xp / baseXP)
     * 
     * @param currentXP Current XP
     * @param baseXPPerLevel Base XP required for level 1
     * @return Current level
     */
    public static int calculateLevel(BigNumber currentXP, BigNumber baseXPPerLevel) {
        BigNumber levelSquared = currentXP.divide(baseXPPerLevel);
        return levelSquared.sqrt().toInt();
    }
    
    /**
     * Calculate XP required for a specific level
     * 
     * @param level Target level
     * @param baseXPPerLevel Base XP required
     * @return Total XP needed
     */
    public static BigNumber xpForLevel(int level, BigNumber baseXPPerLevel) {
        BigNumber levelBig = new BigNumber(level);
        return levelBig.pow(2).multiply(baseXPPerLevel);
    }
    
    /**
     * Diminishing returns formula: value / (value + constant)
     * Output approaches 1 as value increases
     * 
     * @param value Input value
     * @param constant Determines how quickly it approaches the limit
     * @return Output between 0 and 1
     */
    public static BigNumber diminishingReturns(BigNumber value, BigNumber constant) {
        BigNumber denominator = value.add(constant);
        return value.divide(denominator);
    }
    
    /**
     * Calculate optimal purchase count to maximize efficiency
     * (For when you want to buy generators in bulk)
     * 
     * @param currentResources Available resources
     * @param baseCost Base cost
     * @param growthRate Cost multiplier
     * @param currentOwned Currently owned
     * @param targetPercentSpend What % of resources to spend (0.0 to 1.0)
     * @return Optimal count to buy
     */
    public static int optimalBulkPurchase(BigNumber currentResources, 
                                           BigNumber baseCost, 
                                           BigNumber growthRate, 
                                           int currentOwned, 
                                           double targetPercentSpend) {
        BigNumber budgetToSpend = currentResources.multiply(new BigNumber(targetPercentSpend));
        return maxAffordable(budgetToSpend, baseCost, growthRate, currentOwned);
    }
    
    /**
     * Calculate break-even time for an investment
     * (How long until generator pays for itself)
     * 
     * @param cost Cost of the generator
     * @param productionIncrease How much it increases production per second
     * @return Time in seconds to break even
     */
    public static BigNumber breakEvenTime(BigNumber cost, BigNumber productionIncrease) {
        if (productionIncrease.lessThanOrEqual(BigNumber.ZERO)) {
            return new BigNumber(Double.POSITIVE_INFINITY);
        }
        return cost.divide(productionIncrease);
    }
}
