package com.hcl.expensetracker.service;

import com.hcl.expensetracker.dto.IncomeRequest;
import com.hcl.expensetracker.dto.IncomeResponse;
import com.hcl.expensetracker.entity.Income;
import com.hcl.expensetracker.entity.IncomeSource;
import com.hcl.expensetracker.entity.User;
import com.hcl.expensetracker.exception.ApiException;
import com.hcl.expensetracker.exception.ResourceNotFoundException;
import com.hcl.expensetracker.repository.IncomeRepository;
import com.hcl.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public IncomeResponse createIncome(IncomeRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        Income income = Income.builder()
                .user(user)
                .description(request.getDescription())
                .source(request.getSource())
                .amount(request.getAmount())
                .date(request.getDate())
                .build();

        Income saved = incomeRepository.save(income);
        return mapToResponse(saved);
    }

    public Page<IncomeResponse> getIncomes(String userEmail,
                                           IncomeSource source,
                                           LocalDate startDate,
                                           LocalDate endDate,
                                           Double minAmount,
                                           Double maxAmount,
                                           Pageable pageable) {

        User user = userRepository.findByEmail(userEmail).orElseThrow();

        Specification<Income> spec = Specification.where(byUser(user.getId()));

        if (source != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("source"), source));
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

        return incomeRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    public void deleteIncome(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new ApiException("Not authorized to delete this income");
        }
        incomeRepository.delete(income);
    }

    private Specification<Income> byUser(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    private IncomeResponse mapToResponse(Income e) {
        return IncomeResponse.builder()
                .id(e.getId())
                .description(e.getDescription())
                .source(e.getSource())
                .amount(e.getAmount())
                .date(e.getDate())
                .build();
    }
}
