package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.ExpenseDTO;
import com.kadosh.moneymanager.dto.IncomeDTO;
import com.kadosh.moneymanager.dto.RecentTransactionDTO;
import com.kadosh.moneymanager.entity.ProfileEntity;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Stream.concat;

@Service
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public DashboardService(IncomeService incomeService, ExpenseService expenseService, ProfileService profileService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.profileService = profileService;
    }

    public Map<String, Object> getDashboardData() {
        ProfileEntity profile = profileService.getCurrentProfile();

        Map<String, Object> returnValue = new LinkedHashMap<>();
        List<IncomeDTO> latestIncomes = incomeService.getLatest5IncomesForCurrentUser();
        List<ExpenseDTO> latestExpenses = expenseService.getLatest5ExpensesForCurrentUser();

        List<RecentTransactionDTO> recentTransaction = concat(latestIncomes.stream().map(income ->
                new RecentTransactionDTO(
                        income.getId(),
                        profile.getId(),
                        income.getIcon(),
                        income.getName(),
                        income.getAmount(),
                        income.getDate(),
                        income.getCreatedAt(),
                        income.getUpdatedAt(),
                        "income"
                )
        ), latestExpenses.stream().map(expense ->
                new RecentTransactionDTO(
                        expense.getId(),
                        profile.getId(),
                        expense.getIcon(),
                        expense.getName(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getCreatedAt(),
                        expense.getUpdatedAt(),
                        "expense"
                )
        ))
                .sorted((a, b) -> {
                    int cmp = b.getDate().compareTo(a.getDate());

                    if(cmp == 0 && a.getCreatedAt() != null & b.getCreatedAt() != null)
                        return b.getCreatedAt().compareTo(a.getCreatedAt());

                    return cmp;
                })
                .toList();

        returnValue.put(
                "totalBalance",
                incomeService.getTotalIncomesForCurrentUser()
                        .subtract(expenseService.getTotalExpensesForCurrentUser())
        );
        returnValue.put("totalIncome", incomeService.getTotalIncomesForCurrentUser());
        returnValue.put("totalExpense", expenseService.getTotalExpensesForCurrentUser());
        returnValue.put("recent5Expense", latestExpenses);
        returnValue.put("recent5Income", latestIncomes);
        returnValue.put("recentTransactions", recentTransaction);

        return returnValue;
    }


}