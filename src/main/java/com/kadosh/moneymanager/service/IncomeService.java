package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.ExpenseDTO;
import com.kadosh.moneymanager.dto.IncomeDTO;
import com.kadosh.moneymanager.entity.CategoryEntity;
import com.kadosh.moneymanager.entity.ExpenseEntity;
import com.kadosh.moneymanager.entity.IncomeEntity;
import com.kadosh.moneymanager.entity.ProfileEntity;
import com.kadosh.moneymanager.repository.CategoryRepository;
import com.kadosh.moneymanager.repository.ExpenseRepository;
import com.kadosh.moneymanager.repository.IncomeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class IncomeService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;
    private final IncomeRepository incomeRepository;

    public IncomeService(ProfileService profileService, CategoryRepository categoryRepository, IncomeRepository incomeRepository) {
        this.profileService = profileService;
        this.categoryRepository = categoryRepository;
        this.incomeRepository = incomeRepository;
    }

    public IncomeDTO addIncome(IncomeDTO dto) {
        var profile = profileService.getCurrentProfile();
        var category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        IncomeEntity newExpense = toEntity(dto, profile, category);
        newExpense = incomeRepository.save(newExpense);
        return toDTO(newExpense);
    }

    public List<IncomeDTO> getCurrentMonthIncomesForCurrentUser() {
        var profile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        return incomeRepository
                .findByProfileIdAndDateBetween(profile.getId(), startDate, endDate)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public void deleteIncome(Long incomeId) {
        var profile = profileService.getCurrentProfile();
        var entity = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new RuntimeException("Income not found."));

        if(!entity.getProfile().getId().equals(profile.getId()))
            throw new RuntimeException("Unauthorized to delete this income.");

        incomeRepository.delete(entity);
    }

    public List<IncomeDTO> getLatest5IncomesForCurrentUser() {
        var profile = profileService.getCurrentProfile();
        var entity = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return entity.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalIncomesForCurrentUser() {
        var profile = profileService.getCurrentProfile();
        BigDecimal total = incomeRepository.findTotalExpenseByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        var profile = profileService.getCurrentProfile();

        return incomeRepository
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

    private IncomeEntity toEntity(IncomeDTO dto, ProfileEntity profile, CategoryEntity category) {
        var newExpense = new IncomeEntity();

        newExpense.setName(dto.getName());
        newExpense.setIcon(dto.getIcon());
        newExpense.setAmount(dto.getAmount());
        newExpense.setDate(dto.getDate());
        newExpense.setProfile(profile);
        newExpense.setCategory(category);

        return newExpense;
    }

    private IncomeDTO toDTO(IncomeEntity entity) {
        var newExpense = new IncomeDTO();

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