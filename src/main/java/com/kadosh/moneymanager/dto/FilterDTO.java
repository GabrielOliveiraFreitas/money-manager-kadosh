package com.kadosh.moneymanager.dto;

import java.time.LocalDate;
import java.util.Objects;

public class FilterDTO {

    private String type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String keyword;
    private String sortField;
    private String sortOrder;

    public FilterDTO() {}

    public FilterDTO(String type, LocalDate startDate, LocalDate endDate, String keyword, String sortField, String sortOrder) {
        this.type = type;
        this.startDate = startDate;
        this.endDate = endDate;
        this.keyword = keyword;
        this.sortField = sortField;
        this.sortOrder = sortOrder;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FilterDTO filterDTO = (FilterDTO) o;
        return Objects.equals(type, filterDTO.type) && Objects.equals(startDate, filterDTO.startDate) && Objects.equals(endDate, filterDTO.endDate) && Objects.equals(keyword, filterDTO.keyword) && Objects.equals(sortField, filterDTO.sortField) && Objects.equals(sortOrder, filterDTO.sortOrder);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, startDate, endDate, keyword, sortField, sortOrder);
    }

}