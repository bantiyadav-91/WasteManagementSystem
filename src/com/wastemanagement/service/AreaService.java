package com.wastemanagement.service;

import com.wastemanagement.dao.AreaDAO;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.util.SearchText;
import com.wastemanagement.util.ValidationUtil;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class AreaService implements CrudService<CollectionArea> {

    private final AreaDAO areaDAO = new AreaDAO();

    @Override
    public void add(CollectionArea item) throws ValidationException, SQLException {
        validate(item);
        areaDAO.insert(item);
    }

    @Override
    public void update(CollectionArea item) throws ValidationException, SQLException {
        if (item.getAreaId() <= 0) {
            throw new ValidationException("Select an area before updating it.");
        }
        validate(item);
        areaDAO.update(item);
    }

    @Override
    public void delete(int id) throws ValidationException, SQLException {
        if (id <= 0) {
            throw new ValidationException("Select an area before deleting it.");
        }
        try {
            areaDAO.delete(id);
        } catch (SQLException ex) {
            if (ex instanceof SQLIntegrityConstraintViolationException
                    || ex.getErrorCode() == 1451 || ex.getErrorCode() == 1452) {
                throw new ValidationException(
                        "This area is used by collection records, so it cannot be deleted.");
            }
            throw ex;
        }
    }

    @Override
    public List<CollectionArea> findAll() throws SQLException {
        return areaDAO.findAll();
    }

    public List<CollectionArea> search(String text) throws ValidationException, SQLException {
        String term = text == null ? "" : text.trim();
        if (term.isEmpty()) {
            throw new ValidationException("Enter an area name to search.");
        }
        return areaDAO.searchByName(SearchText.contains(term));
    }

    private void validate(CollectionArea item) throws ValidationException {
        item.setAreaName(ValidationUtil.requireText(item.getAreaName(), "Area name", 3, 100));
        item.setLocation(ValidationUtil.requireText(item.getLocation(), "Location", 3, 150));
        item.setWardNumber(ValidationUtil.requireText(item.getWardNumber(), "Ward number", 1, 20));
        item.setResponsiblePerson(ValidationUtil.requirePersonName(item.getResponsiblePerson(), "Responsible person"));
        item.setContactNumber(ValidationUtil.requirePhone(item.getContactNumber()));
        if (!"Active".equals(item.getStatus()) && !"Inactive".equals(item.getStatus())) {
            throw new ValidationException("Select a status.");
        }
    }
}
