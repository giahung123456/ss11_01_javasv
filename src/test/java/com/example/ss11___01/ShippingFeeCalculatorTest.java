package com.example.ss11___01;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ShippingFeeCalculator();
    }

    @Test
    @DisplayName("1. Cân nặng <= 1kg và khoảng cách < 10km")
    void testWeightLessThanOneAndDistanceLessThanTen() {

        double fee = calculator.calculateFee(0.8, 5);
        assertThat(fee).isEqualTo(50000.0);
    }

    @Test
    @DisplayName("2. Cân nặng > 1kg (số nguyên) và khoảng cách từ 10km đến dưới 50km")
    void testWeightIntegerMoreThanOneAndDistanceInMiddleRange() {

        double fee = calculator.calculateFee(3.0, 20.0);
        assertThat(fee).isEqualTo(170000.0);
    }

    @Test
    @DisplayName("3. Cân nặng số lẻ (làm tròn lên) và khoảng cách >= 50km")
    void testWeightDecimalAndDistanceGreaterWithCeil() {

        double fee = calculator.calculateFee(1.5, 60.0);
        assertThat(fee).isEqualTo(300000.0);

        double fee2 = calculator.calculateFee(2.3, 50.0);
        assertThat(fee2).isEqualTo(70000.0 + (50 * 4000));
    }

    @Test
    @DisplayName("4. Kiểm thử các giá trị biên chính xác tại 10km và 50km")
    void testDistanceBoundaryValues() {

        double feeAt10Km = calculator.calculateFee(1.0, 10.0);
        assertThat(feeAt10Km).isEqualTo(100000.0);


        double feeAt50Km = calculator.calculateFee(1.0, 50.0);
        assertThat(feeAt50Km).isEqualTo(250000.0);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 10",
            "-1.5, 20",
            "2, 0",
            "2, -5"
    })
    @DisplayName("5. Đầu vào không hợp lệ phải ném IllegalArgumentException")
    void testInvalidInputThrowsException(double weight, double distance) {
        assertThatThrownBy(() -> calculator.calculateFee(weight, distance))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weight and distance must be positive");
    }
}