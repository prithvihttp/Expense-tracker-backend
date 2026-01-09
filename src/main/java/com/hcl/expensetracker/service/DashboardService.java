package com.hcl.expensetracker.service;

import com.hcl.expensetracker.dto.PnLSummaryResponse;
import com.hcl.expensetracker.entity.Expense;
import com.hcl.expensetracker.entity.Income;
import com.hcl.expensetracker.entity.User;
import com.hcl.expensetracker.repository.ExpenseRepository;
import com.hcl.expensetracker.repository.IncomeRepository;
import com.hcl.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public PnLSummaryResponse getPnL(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        double totalIncome = incomeRepository.findAll(byUserIncome(user.getId()))
                .stream().mapToDouble(Income::getAmount).sum();
        double totalExpense = expenseRepository.findAll(byUserExpense(user.getId()))
                .stream().mapToDouble(Expense::getAmount).sum();

        return PnLSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netPnl(totalIncome - totalExpense)
                .build();
    }

    private Specification<Income> byUserIncome(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    private Specification<Expense> byUserExpense(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }
}
