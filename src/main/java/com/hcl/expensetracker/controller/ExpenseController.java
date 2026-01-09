package com.hcl.expensetracker.controller;

import com.hcl.expensetracker.dto.ExpenseRequest;
import com.hcl.expensetracker.dto.ExpenseResponse;
import com.hcl.expensetracker.entity.ExpenseCategory;
import com.hcl.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseRequest request,
                                                         Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request, email));
    }

    @GetMapping
    public Page<ExpenseResponse> getExpenses(Authentication authentication,
                                             @RequestParam(required = false) ExpenseCategory category,
                                             @RequestParam(required = false)
                                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                             @RequestParam(required = false)
                                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                             @RequestParam(required = false) Double minAmount,
                                             @RequestParam(required = false) Double maxAmount,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(defaultValue = "date,desc") String sort) {

        String email = authentication.getName();
        Sort sortObj = getSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        return expenseService.getExpenses(email, category, startDate, endDate,
                minAmount, maxAmount, pageable);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        expenseService.deleteExpense(id, email);
        return ResponseEntity.noContent().build();
    }

    private Sort getSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "asc";
        return "desc".equalsIgnoreCase(direction)
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();
    }
}
