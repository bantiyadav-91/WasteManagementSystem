package com.wastemanagement.service;

import com.wastemanagement.dao.AreaDAO;
import com.wastemanagement.dao.CategoryDAO;
import com.wastemanagement.dao.CollectionDAO;
import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.model.WasteCollection;
import com.wastemanagement.util.ValidationUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CollectionService implements CrudService<WasteCollection> {

    private static final Set<String> STATUSES = new HashSet<String>(Arrays.asList(
            "Pending", "Collected", "Processed"));

    private final CollectionDAO collectionDAO = new CollectionDAO();
    private final AreaDAO areaDAO = new AreaDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    public void add(WasteCollection item) throws ValidationException, SQLException {
        validate(item);
        save(item, true);
    }

    @Override
    public void update(WasteCollection item) throws ValidationException, SQLException {
        if (item.getCollectionId() <= 0) {
            throw new ValidationException("Select a collection record before updating it.");
        }
        validate(item);
        save(item, false);
    }

    // REPORT:START collection-transaction
    private void save(WasteCollection item, boolean inserting) throws ValidationException, SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ensureReferences(connection, item, inserting);
                if (inserting) {
                    collectionDAO.insert(connection, item);
                } else {
                    collectionDAO.update(connection, item);
                }
                connection.commit();
            } catch (ValidationException ex) {
                connection.rollback();
                throw ex;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
    // REPORT:END collection-transaction

    private void ensureReferences(Connection connection, WasteCollection item, boolean inserting)
            throws ValidationException, SQLException {
        CollectionArea area = areaDAO.findById(connection, item.getAreaId());
        if (area == null) {
            throw new ValidationException("Select a valid collection area.");
        }
        if (!area.isActive()) {
            Integer existingArea = inserting ? null : collectionDAO.findAreaId(connection, item.getCollectionId());
            if (inserting || existingArea == null || existingArea.intValue() != area.getAreaId()) {
                throw new ValidationException("The selected area is inactive. Choose an active area.");
            }
        }
        WasteCategory category = categoryDAO.findById(connection, item.getCategoryId());
        if (category == null) {
            throw new ValidationException("Select a valid waste category.");
        }
    }

    @Override
    public void delete(int id) throws ValidationException, SQLException {
        if (id <= 0) {
            throw new ValidationException("Select a collection record before deleting it.");
        }
        collectionDAO.delete(id);
    }

    @Override
    public List<WasteCollection> findAll() throws SQLException {
        return collectionDAO.findAll();
    }

    public List<WasteCollection> search(CollectionFilter filter) throws ValidationException, SQLException {
        if (filter.getFromDate() != null && filter.getToDate() != null
                && filter.getFromDate().isAfter(filter.getToDate())) {
            throw new ValidationException("The From date cannot be after the To date.");
        }
        return collectionDAO.search(filter);
    }

    private void validate(WasteCollection item) throws ValidationException {
        if (item.getCollectionDate() == null) {
            throw new ValidationException("Collection date is required.");
        }
        if (item.getCollectionDate().isAfter(java.time.LocalDate.now())) {
            throw new ValidationException("Collection date cannot be in the future.");
        }
        if (item.getCollectionDate().isBefore(java.time.LocalDate.of(2020, 1, 1))) {
            throw new ValidationException("Collection date cannot be earlier than 2020-01-01.");
        }
        if (item.getAreaId() <= 0) {
            throw new ValidationException("Select a collection area.");
        }
        if (item.getCategoryId() <= 0) {
            throw new ValidationException("Select a waste category.");
        }
        if (item.getQuantityKg() == null || item.getQuantityKg().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Waste quantity must be greater than zero.");
        }
        item.setCollectorName(ValidationUtil.requirePersonName(item.getCollectorName(), "Collector name"));
        if (!STATUSES.contains(item.getCollectionStatus())) {
            throw new ValidationException("Select a collection status.");
        }
        item.setRemarks(ValidationUtil.optionalText(item.getRemarks(), "Remarks", 255));
    }
}
