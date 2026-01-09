package com.hcl.expensetracker.service;

import com.hcl.expensetracker.dto.ExpenseRequest;
import com.hcl.expensetracker.dto.ExpenseResponse;
import com.hcl.expensetracker.entity.Expense;
import com.hcl.expensetracker.entity.ExpenseCategory;
import com.hcl.expensetracker.entity.User;
import com.hcl.expensetracker.exception.ApiException;
import com.hcl.expensetracker.exception.ResourceNotFoundException;
import com.hcl.expensetracker.repository.ExpenseRepository;
import com.hcl.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseResponse createExpense(ExpenseRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        Expense expense = Expense.builder()
                .user(user)
                .description(request.getDescription())
                .category(request.getCategory())
                .amount(request.getAmount())
                .date(request.getDate())
                .build();

        Expense saved = expenseRepository.save(expense);
        return mapToResponse(saved);
    }

    public Page<ExpenseResponse> getExpenses(String userEmail,
                                             ExpenseCategory category,
                                             LocalDate startDate,
                                             LocalDate endDate,
                                             Double minAmount,
                                             Double maxAmount,
                                             Pageable pageable) {

        User user = userRepository.findByEmail(userEmail).orElseThrow();

        Specification<Expense> spec = Specification.where(byUser(user.getId()));

        if (category != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        }
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), startDate));
        }
        if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("date"), endDate));
        }
        if (minAmount != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("amount"), minAmount));
        }
        if (maxAmount != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("amount"), maxAmount));
        }

        return expenseRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    public void deleteExpense(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ApiException("Not authorized to delete this expense");
        }
        expenseRepository.delete(expense);
    }

    private Specification<Expense> byUser(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    private ExpenseResponse mapToResponse(Expense e) {
        return ExpenseResponse.builder()
                .id(e.getId())
                .description(e.getDescription())
                .category(e.getCategory())
                .amount(e.getAmount())
                .date(e.getDate())
                .build();
    }
}
