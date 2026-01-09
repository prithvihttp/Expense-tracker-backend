package com.hcl.expensetracker.dto;

import com.hcl.expensetracker.entity.ExpenseCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ExpenseRequest {

    @NotBlank
    private String description;

    @NotNull
    private ExpenseCategory category;

    @NotNull
    @Positive
    private Double amount;

    @NotNull
    private LocalDate date;
}
