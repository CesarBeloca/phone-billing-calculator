package com.phonecompany;

import com.phonecompany.billing.TelephoneBillCalculator;
import com.phonecompany.billing.TelephoneBillCalculatorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class TelephoneBillCalculatorTest {

    private TelephoneBillCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new TelephoneBillCalculatorImpl();
    }

    @Test
    void testSingleCallWithinPeak() {
        String log = "420774567453,13-01-2020 08:00:00,13-01-2020 08:01:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("0.00");
    }

    @Test
    void testSingleCallOffPeak() {
        String log = "420774567453,13-01-2020 16:00:00,13-01-2020 16:01:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("0.00");
    }

    @Test
    void testCrossingPeakBoundary() {
        String log = "420774567453,13-01-2020 07:59:30,13-01-2020 08:00:30";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("0.00");
    }

    @Test
    void testLongCallAllPeak() {
        String log = "420774567453,13-01-2020 08:00:00,13-01-2020 08:10:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("0.00");
    }

    @Test
    void testLongCallMixedRates() {
        String log = "420774567453,13-01-2020 07:59:00,13-01-2020 08:05:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("0.00");
    }

    // Multiple calls – promotional rule applies
    @Test
    void testPromotionSingleMostFrequent() {
        String log = "420774567453,13-01-2020 08:00:00,13-01-2020 08:01:00\n" +
                "420774567453,13-01-2020 09:00:00,13-01-2020 09:01:00\n" +
                "420776562353,18-01-2020 08:59:20,18-01-2020 09:10:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("6.20");
    }

    @Test
    void testPromotionTieHighestNumeric() {
        String log = "111,13-01-2020 08:00:00,13-01-2020 08:01:00\n" +
                "111,13-01-2020 09:00:00,13-01-2020 09:01:00\n" +
                "222,13-01-2020 08:00:00,13-01-2020 08:01:00\n" +
                "222,13-01-2020 09:00:00,13-01-2020 09:01:00\n" +
                "333,13-01-2020 08:00:00,13-01-2020 08:01:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("3.00");
    }

    @Test
    void testMultipleLinesWithSpaces() {
        String log = " 420774567453 , 13-01-2020 08:00:00 , 13-01-2020 08:01:00 \n" +
                "420776562353,18-01-2020 08:59:20,18-01-2020 09:10:00";
        BigDecimal result = calculator.calculate(log);
        assertThat(result).isEqualByComparingTo("1.00");
    }

    @Test
    void testEmptyInput() {
        assertThat(calculator.calculate(null)).isEqualByComparingTo("0.00");
        assertThat(calculator.calculate("")).isEqualByComparingTo("0.00");
        assertThat(calculator.calculate("   ")).isEqualByComparingTo("0.00");
    }
}