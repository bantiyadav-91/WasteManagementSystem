package com.wastemanagement.service;

import com.wastemanagement.dao.CategoryDAO;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.util.SearchText;
import com.wastemanagement.util.ValidationUtil;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryService implements CrudService<WasteCategory> {

    private static final Set<String> WASTE_TYPES = new HashSet<String>(Arrays.asList(
            "Biodegradable", "Non-Biodegradable", "Hazardous", "Mixed"));
    private static final Set<String> RECYCLING = new HashSet<String>(Arrays.asList(
            "Recyclable", "Partially Recyclable", "Non-Recyclable"));

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    public void add(WasteCategory item) throws ValidationException, SQLException {
        validate(item);
        try {
            categoryDAO.insert(item);
        } catch (SQLException ex) {
            throw translate(ex, "A category with this name already exists.");
        }
    }

    @Override
    public void update(WasteCategory item) throws ValidationException, SQLException {
        if (item.getCategoryId() <= 0) {
            throw new ValidationException("Select a category before updating it.");
        }
        validate(item);
        try {
            categoryDAO.update(item);
        } catch (SQLException ex) {
            throw translate(ex, "A category with this name already exists.");
        }
    }

    @Override
    public void delete(int id) throws ValidationException, SQLException {
        if (id <= 0) {
            throw new ValidationException("Select a category before deleting it.");
        }
        try {
            categoryDAO.delete(id);
        } catch (SQLException ex) {
            throw translate(ex, "This category could not be deleted.");
        }
    }

    @Override
    public List<WasteCategory> findAll() throws SQLException {
        return categoryDAO.findAll();
    }

    public List<WasteCategory> search(String text) throws ValidationException, SQLException {
        String term = text == null ? "" : text.trim();
        if (term.isEmpty()) {
            throw new ValidationException("Enter a category name to search.");
        }
        return categoryDAO.searchByName(SearchText.contains(term));
    }

    private void validate(WasteCategory item) throws ValidationException {
        item.setCategoryName(ValidationUtil.requireText(item.getCategoryName(), "Category name", 3, 80));
        item.setDescription(ValidationUtil.optionalText(item.getDescription(), "Description", 255));
        if (!WASTE_TYPES.contains(item.getWasteType())) {
            throw new ValidationException("Select a waste type.");
        }
        if (!RECYCLING.contains(item.getRecyclingStatus())) {
            throw new ValidationException("Select a recycling status.");
        }
    }

    private SQLException translate(SQLException ex, String duplicateMessage) throws ValidationException {
        if (ex instanceof SQLIntegrityConstraintViolationException || ex.getErrorCode() == 1062
                || ex.getErrorCode() == 1451 || ex.getErrorCode() == 1452) {
            if (ex.getErrorCode() == 1451 || ex.getErrorCode() == 1452) {
                throw new ValidationException(
                        "This category is used by collection records, so it cannot be deleted.");
            }
            throw new ValidationException(duplicateMessage);
        }
        return ex;
    }
}
