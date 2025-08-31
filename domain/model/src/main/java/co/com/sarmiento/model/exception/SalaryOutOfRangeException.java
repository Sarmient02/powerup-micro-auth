package co.com.sarmiento.model.exception;

import java.math.BigDecimal;

public class SalaryOutOfRangeException extends CustomValidationException {
    private static final String DEFAULT_MESSAGE = "Base salary must be between %s and %s";
    private final BigDecimal salary;
    private final BigDecimal minSalary;
    private final BigDecimal maxSalary;

    public SalaryOutOfRangeException(BigDecimal salary, BigDecimal minSalary, BigDecimal maxSalary) {
        super(String.format(DEFAULT_MESSAGE, minSalary, maxSalary));
        this.salary = salary;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }

    public SalaryOutOfRangeException(String property, String message, BigDecimal salary,
                                     BigDecimal minSalary, BigDecimal maxSalary) {
        super(property, message);
        this.salary = salary;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public BigDecimal getMinSalary() {
        return minSalary;
    }

    public BigDecimal getMaxSalary() {
        return maxSalary;
    }
}
