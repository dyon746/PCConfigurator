package com.example.pcconfigurator;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class PowerCalculatorTest {
    @Test public void normalLoad() { assertEquals(392, PowerCalculator.load(117, 200)); }
    @Test public void manufacturerMinimum() { assertEquals(650, PowerCalculator.recommend(117, 200, 650)); }
    @Test public void powerfulBuild() { assertEquals(850, PowerCalculator.recommend(253, 320, 750)); }
    @Test public void lowPowerBuild() { assertEquals(450, PowerCalculator.recommend(88, 132, 450)); }
    @Test public void reserveAndRounding() { assertEquals(550, PowerCalculator.recommend(117, 230, 450)); }
    @Test(expected = IllegalArgumentException.class) public void invalidCpu() { PowerCalculator.recommend(0, 200, 650); }
}
