package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.utilities.AppConfig;

import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

/** Configurable low-stock thresholds per blood group. */
public class ThresholdDAO {

    public Map<BloodGroup, Integer> findAll() throws SQLException {
        Map<BloodGroup, Integer> map = new EnumMap<>(BloodGroup.class);
        for (BloodGroup g : BloodGroup.values()) map.put(g, AppConfig.DEFAULT_LOW_STOCK_THRESHOLD);
        DBHelper.query("SELECT blood_group, min_units FROM stock_thresholds", rs -> {
            map.put(DBHelper.getBloodGroup(rs, "blood_group"), rs.getInt("min_units"));
            return null;
        });
        return map;
    }

    public void save(BloodGroup group, int minUnits) throws SQLException {
        DBHelper.update("INSERT INTO stock_thresholds (blood_group, min_units) VALUES (?, ?) "
                      + "ON DUPLICATE KEY UPDATE min_units = VALUES(min_units)", group, minUnits);
    }
}
