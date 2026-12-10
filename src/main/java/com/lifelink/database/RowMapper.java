package com.lifelink.database;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * GENERIC functional interface that converts the current ResultSet row into an object of type T.
 * Every DAO passes a RowMapper (usually a method reference such as this::mapUnit) to DBHelper.
 */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet rs) throws SQLException;
}
