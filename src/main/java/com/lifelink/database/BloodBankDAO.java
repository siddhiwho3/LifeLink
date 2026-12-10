package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.model.BloodBank;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** CRUD for blood banks, plus stock-per-bank lookup. */
public class BloodBankDAO {

    private static final String SELECT =
            "SELECT b.*, h.name AS hospital_name FROM blood_banks b LEFT JOIN hospitals h ON h.hospital_id = b.hospital_id ";

    private BloodBank map(ResultSet rs) throws SQLException {
        BloodBank b = new BloodBank();
        b.setBankId(rs.getInt("bank_id"));
        b.setName(rs.getString("name"));
        b.setHospitalId(DBHelper.getNullableInt(rs, "hospital_id"));
        b.setHospitalName(rs.getString("hospital_name"));
        b.setAddress(rs.getString("address"));
        b.setCity(rs.getString("city"));
        b.setPhone(rs.getString("phone"));
        b.setEmail(rs.getString("email"));
        b.setLicenseNo(rs.getString("license_no"));
        b.setActive(rs.getBoolean("is_active"));
        return b;
    }

    public List<BloodBank> findAll(boolean activeOnly) throws SQLException {
        return DBHelper.query(SELECT + (activeOnly ? "WHERE b.is_active = 1 " : "") + "ORDER BY b.city, b.name", this::map);
    }

    public BloodBank findById(int bankId) throws SQLException {
        return DBHelper.queryOne(SELECT + "WHERE b.bank_id = ?", this::map, bankId);
    }

    /** Active banks with their AVAILABLE stock per blood group filled in. */
    public List<BloodBank> findAllWithStock() throws SQLException {
        List<BloodBank> banks = findAll(true);
        Map<Integer, BloodBank> byId = new HashMap<>();
        for (BloodBank b : banks) byId.put(b.getBankId(), b);
        DBHelper.query(
                "SELECT bank_id, blood_group, COUNT(*) AS cnt FROM blood_inventory "
              + "WHERE status = 'AVAILABLE' AND expiry_date >= CURDATE() GROUP BY bank_id, blood_group",
                rs -> {
                    BloodBank b = byId.get(rs.getInt("bank_id"));
                    BloodGroup g = DBHelper.getBloodGroup(rs, "blood_group");
                    if (b != null && g != null) b.getStock().put(g, rs.getInt("cnt"));
                    return null;
                });
        return banks;
    }

    public int insert(BloodBank b) throws SQLException {
        return DBHelper.insert(
                "INSERT INTO blood_banks (name, hospital_id, address, city, phone, email, license_no, is_active) VALUES (?,?,?,?,?,?,?,?)",
                b.getName(), b.getHospitalId(), b.getAddress(), b.getCity(), b.getPhone(), b.getEmail(), b.getLicenseNo(), b.isActive());
    }

    public void update(BloodBank b) throws SQLException {
        DBHelper.update(
                "UPDATE blood_banks SET name = ?, hospital_id = ?, address = ?, city = ?, phone = ?, email = ?, license_no = ?, is_active = ? "
              + "WHERE bank_id = ?",
                b.getName(), b.getHospitalId(), b.getAddress(), b.getCity(), b.getPhone(), b.getEmail(), b.getLicenseNo(),
                b.isActive(), b.getBankId());
    }

    public int countActive() throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM blood_banks WHERE is_active = 1");
    }

    public List<String> findCities() throws SQLException {
        return DBHelper.query("SELECT DISTINCT city FROM blood_banks WHERE is_active = 1 ORDER BY city", rs -> rs.getString(1));
    }
}
