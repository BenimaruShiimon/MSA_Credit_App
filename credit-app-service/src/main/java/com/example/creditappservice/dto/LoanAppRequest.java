package com.example.creditappservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LoanAppRequest {
    @NotNull
    @DecimalMin(value = "0.01", message = "Сумма кредита не может быть нулем или меньше нуля!")
    private BigDecimal amount;

    @NotNull
    @Min(value = 1, message = "Минимальный срок кредита - 1 месяц!")
    private Integer termMonths;

    @NotNull
    @Min(value = 570, message = "Кредитный рейтинг не может быть менее среднего значения в 570 баллов!") //взял среднее значение из рейтингов
    private Integer creditScore;

    @NotNull
    @DecimalMin(value = "0.0", message = "Доход должен иметь положительное значение!")
    private BigDecimal income;

    @NotNull
    @DecimalMin(value = "0.0", message = "Нагрузка по кредиту не может быть отрицательной!")
    private BigDecimal currentDebtLoad;
}
