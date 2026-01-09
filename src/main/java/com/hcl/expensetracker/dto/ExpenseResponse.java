package com.hcl.expensetracker.dto;

import com.hcl.expensetracker.entity.ExpenseCategory;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class ExpenseResponse {

    private Long id;
    private String description;
    private ExpenseCategory category;
    private Double amount;
    private LocalDate date;
}
