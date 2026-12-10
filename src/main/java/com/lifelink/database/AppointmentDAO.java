package com.lifelink.database;

import com.lifelink.enums.AppointmentStatus;
import com.lifelink.model.Appointment;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data access for appointments. */
public class AppointmentDAO {

    private static final String SELECT =
            "SELECT a.*, u.full_name AS donor_name, d.blood_group, b.name AS bank_name "
          + "FROM appointments a "
          + "JOIN donors d ON d.donor_id = a.donor_id "
          + "JOIN users u ON u.user_id = d.user_id "
          + "JOIN blood_banks b ON b.bank_id = a.bank_id ";

    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setDonorId(rs.getInt("donor_id"));
        a.setDonorName(rs.getString("donor_name"));
        a.setBloodGroup(DBHelper.getBloodGroup(rs, "blood_group"));
        a.setBankId(rs.getInt("bank_id"));
        a.setBankName(rs.getString("bank_name"));
        a.setAppointmentTime(DBHelper.getDateTime(rs, "appointment_time"));
        a.setStatus(DBHelper.getEnum(rs, "status", AppointmentStatus.class));
        a.setNotes(rs.getString("notes"));
        return a;
    }

    public int insert(Appointment a) throws SQLException {
        return DBHelper.insert(
                "INSERT INTO appointments (donor_id, bank_id, appointment_time, status, notes) VALUES (?,?,?,?,?)",
                a.getDonorId(), a.getBankId(), a.getAppointmentTime(), a.getStatus(), a.getNotes());
    }

    public Appointment findById(int id) throws SQLException {
        return DBHelper.queryOne(SELECT + "WHERE a.appointment_id = ?", this::map, id);
    }

    public List<Appointment> find(Integer bankId, Integer donorId, AppointmentStatus status) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (bankId != null) { sql.append("AND a.bank_id = ? "); params.add(bankId); }
        if (donorId != null) { sql.append("AND a.donor_id = ? "); params.add(donorId); }
        if (status != null) { sql.append("AND a.status = ? "); params.add(status); }
        sql.append("ORDER BY (a.status = 'SCHEDULED') DESC, a.appointment_time DESC");
        return DBHelper.query(sql.toString(), this::map, params.toArray());
    }

    public void updateStatus(int id, AppointmentStatus status) throws SQLException {
        DBHelper.update("UPDATE appointments SET status = ? WHERE appointment_id = ?", status, id);
    }

    public void updateStatus(Connection c, int id, AppointmentStatus status) throws SQLException {
        DBHelper.update(c, "UPDATE appointments SET status = ? WHERE appointment_id = ?", status, id);
    }

    public boolean hasScheduledOn(int donorId, LocalDate day) throws SQLException {
        return DBHelper.queryInt(
                "SELECT COUNT(*) FROM appointments WHERE donor_id = ? AND status = 'SCHEDULED' AND DATE(appointment_time) = ?",
                donorId, day) > 0;
    }

    public int countUpcoming(Integer bankId) throws SQLException {
        return bankId == null
                ? DBHelper.queryInt("SELECT COUNT(*) FROM appointments WHERE status = 'SCHEDULED' AND appointment_time >= NOW()")
                : DBHelper.queryInt("SELECT COUNT(*) FROM appointments WHERE status = 'SCHEDULED' AND appointment_time >= NOW() AND bank_id = ?", bankId);
    }
}
