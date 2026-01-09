package com.hcl.expensetracker.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PnLSummaryResponse {

    private Double totalIncome;
    private Double totalExpense;
    private Double netPnl;
}
