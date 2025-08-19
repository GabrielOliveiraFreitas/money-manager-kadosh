package com.kadosh.moneymanager.controller;

import com.kadosh.moneymanager.dto.ExpenseDTO;
import com.kadosh.moneymanager.dto.IncomeDTO;
import com.kadosh.moneymanager.service.IncomeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<IncomeDTO> addExpense(@RequestBody IncomeDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(incomeService.addIncome(dto));
    }

    @GetMapping
    public ResponseEntity<List<IncomeDTO>> getIncomes() {
        return ResponseEntity
                .ok(incomeService.getCurrentMonthIncomesForCurrentUser());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return ResponseEntity.noContent().build();
    }

}