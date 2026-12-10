package com.lifelink.service;

import com.lifelink.database.BloodBankDAO;
import com.lifelink.database.HospitalDAO;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.BloodBank;
import com.lifelink.model.Hospital;
import com.lifelink.utilities.StringUtils;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Hospitals and blood banks. */
public class FacilityService {

    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final BloodBankDAO bankDAO = new BloodBankDAO();
    private final AuditService audit = new AuditService();

    public List<Hospital> getHospitals() throws DataAccessException {
        try {
            return hospitalDAO.findAll();
        } catch (SQLException e) {
            throw new DataAccessException("Could not load hospitals.", e);
        }
    }

    public List<BloodBank> getBanks(boolean activeOnly) throws DataAccessException {
        try {
            return bankDAO.findAll(activeOnly);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load blood banks.", e);
        }
    }

    public List<BloodBank> getBanksWithStock() throws DataAccessException {
        try {
            return bankDAO.findAllWithStock();
        } catch (SQLException e) {
            throw new DataAccessException("Could not load blood banks.", e);
        }
    }

    /** Banks in a city (blank = all), with stock. */
    public List<BloodBank> searchBanks(String city) throws DataAccessException {
        List<BloodBank> all = getBanksWithStock();
        if (StringUtils.isBlank(city)) return all;
        List<BloodBank> result = new ArrayList<>();
        for (BloodBank b : all) {
            if (StringUtils.containsIgnoreCase(b.getCity(), city) || StringUtils.containsIgnoreCase(b.getName(), city)) {
                result.add(b);
            }
        }
        return result;
    }

    public List<String> getCities() throws DataAccessException {
        try {
            return bankDAO.findCities();
        } catch (SQLException e) {
            throw new DataAccessException("Could not load cities.", e);
        }
    }

    public void saveHospital(Hospital h) throws LifeLinkException {
        try {
            if (h.getHospitalId() == 0) {
                h.setHospitalId(hospitalDAO.insert(h));
                audit.log("CREATE_HOSPITAL", "HOSPITAL", h.getHospitalId(), h.getName());
            } else {
                hospitalDAO.update(h);
                audit.log("UPDATE_HOSPITAL", "HOSPITAL", h.getHospitalId(), h.getName());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("A hospital with this name already exists in " + h.getCity() + ".");
        } catch (SQLException e) {
            throw new DataAccessException("Could not save hospital.", e);
        }
    }

    public void deleteHospital(Hospital h) throws LifeLinkException {
        try {
            hospitalDAO.delete(h.getHospitalId());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("This hospital is still referenced by other records.");
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete hospital.", e);
        }
        audit.log("DELETE_HOSPITAL", "HOSPITAL", h.getHospitalId(), h.getName());
    }

    public void saveBank(BloodBank b) throws LifeLinkException {
        try {
            if (b.getBankId() == 0) {
                b.setBankId(bankDAO.insert(b));
                audit.log("CREATE_BANK", "BLOOD_BANK", b.getBankId(), b.getName());
            } else {
                bankDAO.update(b);
                audit.log("UPDATE_BANK", "BLOOD_BANK", b.getBankId(), b.getName() + (b.isActive() ? "" : " (inactive)"));
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Licence number '" + b.getLicenseNo() + "' is already registered.");
        } catch (SQLException e) {
            throw new DataAccessException("Could not save blood bank.", e);
        }
    }
}
