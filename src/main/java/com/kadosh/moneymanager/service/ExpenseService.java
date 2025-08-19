package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.ExpenseDTO;
import com.kadosh.moneymanager.entity.CategoryEntity;
import com.kadosh.moneymanager.entity.ExpenseEntity;
import com.kadosh.moneymanager.entity.ProfileEntity;
import com.kadosh.moneymanager.repository.CategoryRepository;
import com.kadosh.moneymanager.repository.ExpenseRepository;
import org.apache.commons.math3.analysis.function.Exp;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    public ExpenseService(ProfileService profileService, CategoryRepository categoryRepository, ExpenseRepository expenseRepository) {
        this.profileService = profileService;
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
    }

    public ExpenseDTO addExpense(ExpenseDTO dto) {
        var profile = profileService.getCurrentProfile();
        var category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        ExpenseEntity newExpense = toEntity(dto, profile, category);
        newExpense = expenseRepository.save(newExpense);
        return toDTO(newExpense);
    }

    public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
        var profile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        return expenseRepository
                .findByProfileIdAndDateBetween(profile.getId(), startDate, endDate)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public void deleteExpense(Long expenseId) {
        var profile = profileService.getCurrentProfile();
        var entity = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found."));

        if(!entity.getProfile().getId().equals(profile.getId()))
            throw new RuntimeException("Unauthorized to delete this expenses.");

        expenseRepository.delete(entity);
    }

    public List<ExpenseDTO> getLatest5ExpensesForCurrentUser() {
        var profile = profileService.getCurrentProfile();
        var entity = expenseRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return entity.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalExpensesForCurrentUser() {
        var profile = profileService.getCurrentProfile();
        BigDecimal total = expenseRepository.findTotalExpenseByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        var profile = profileService.getCurrentProfile();

        return expenseRepository
                .findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                        profile.getId(),
                        startDate,
                        endDate,
                        keyword,
                        sort
                )
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId, LocalDate date) {
        return expenseRepository
                .findByProfileIdAndDate(profileId, date)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private ExpenseEntity toEntity(ExpenseDTO dto, ProfileEntity profile, CategoryEntity category) {
        var newExpense = new ExpenseEntity();

        newExpense.setName(dto.getName());
        newExpense.setIcon(dto.getIcon());
        newExpense.setAmount(dto.getAmount());
        newExpense.setDate(dto.getDate());
        newExpense.setProfile(profile);
        newExpense.setCategory(category);

        return newExpense;
    }

    private ExpenseDTO toDTO(ExpenseEntity entity) {
        var newExpense = new ExpenseDTO();

        newExpense.setId(entity.getId());
        newExpense.setName(entity.getName());
        newExpense.setIcon(entity.getIcon());
        newExpense.setCategoryId(entity.getCategory() != null ? entity.getCategory().getId() : null);
        newExpense.setCategoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A");
        newExpense.setAmount(entity.getAmount());
        newExpense.setDate(entity.getDate());
        newExpense.setCreatedAt(entity.getCreatedAt());
        newExpense.setUpdatedAt(entity.getUpdatedAt());

        return newExpense;
    }

}