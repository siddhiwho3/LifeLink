package com.lifelink.database;

import com.lifelink.model.Hospital;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** CRUD for hospitals. */
public class HospitalDAO {

    private Hospital map(ResultSet rs) throws SQLException {
        Hospital h = new Hospital();
        h.setHospitalId(rs.getInt("hospital_id"));
        h.setName(rs.getString("name"));
        h.setAddress(rs.getString("address"));
        h.setCity(rs.getString("city"));
        h.setPhone(rs.getString("phone"));
        h.setEmail(rs.getString("email"));
        return h;
    }

    public List<Hospital> findAll() throws SQLException {
        return DBHelper.query("SELECT * FROM hospitals ORDER BY name", this::map);
    }

    public int insert(Hospital h) throws SQLException {
        return DBHelper.insert("INSERT INTO hospitals (name, address, city, phone, email) VALUES (?,?,?,?,?)",
                h.getName(), h.getAddress(), h.getCity(), h.getPhone(), h.getEmail());
    }

    public void update(Hospital h) throws SQLException {
        DBHelper.update("UPDATE hospitals SET name = ?, address = ?, city = ?, phone = ?, email = ? WHERE hospital_id = ?",
                h.getName(), h.getAddress(), h.getCity(), h.getPhone(), h.getEmail(), h.getHospitalId());
    }

    public void delete(int hospitalId) throws SQLException {
        DBHelper.update("DELETE FROM hospitals WHERE hospital_id = ?", hospitalId);
    }

    public int count() throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM hospitals");
    }
}
