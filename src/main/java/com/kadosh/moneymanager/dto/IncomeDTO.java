package com.kadosh.moneymanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class IncomeDTO {

    private Long id;
    private String name;
    private String icon;
    private String categoryName;
    private Long CategoryId;
    private BigDecimal amount;
    private LocalDate date;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public IncomeDTO() {}

    public IncomeDTO(Long id, String name, String icon, String categoryName, Long categoryId, BigDecimal amount, LocalDate date, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.categoryName = categoryName;
        CategoryId = categoryId;
        this.amount = amount;
        this.date = date;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getCategoryId() {
        return CategoryId;
    }

    public void setCategoryId(Long categoryId) {
        CategoryId = categoryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        IncomeDTO incomeDTO = (IncomeDTO) o;
        return Objects.equals(id, incomeDTO.id) && Objects.equals(name, incomeDTO.name) && Objects.equals(icon, incomeDTO.icon) && Objects.equals(categoryName, incomeDTO.categoryName) && Objects.equals(CategoryId, incomeDTO.CategoryId) && Objects.equals(amount, incomeDTO.amount) && Objects.equals(date, incomeDTO.date) && Objects.equals(createdAt, incomeDTO.createdAt) && Objects.equals(updatedAt, incomeDTO.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, icon, categoryName, CategoryId, amount, date, createdAt, updatedAt);
    }

}