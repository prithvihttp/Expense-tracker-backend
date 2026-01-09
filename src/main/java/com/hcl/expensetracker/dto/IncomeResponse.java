package com.hcl.expensetracker.dto;

import com.hcl.expensetracker.entity.IncomeSource;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class IncomeResponse {

    private Long id;
    private String description;
    private IncomeSource source;
    private Double amount;
    private LocalDate date;
}
