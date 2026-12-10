package com.lifelink.controller;

import com.lifelink.enums.Feature;
import com.lifelink.exception.UnauthorizedAccessException;
import com.lifelink.model.Admin;
import com.lifelink.model.HospitalStaff;
import com.lifelink.model.User;
import com.lifelink.utilities.Session;

/**
 * Parent of all controllers.
 * Controllers sit between the Swing UI and the services: they check role permissions,
 * convert raw form input into validated objects, and call the service layer.
 */
public abstract class BaseController {

    protected User currentUser() {
        return Session.getCurrentUser();
    }

    /** Throws if nobody is logged in or the current role lacks the feature. */
    protected User requirePermission(Feature feature) throws UnauthorizedAccessException {
        User u = currentUser();
        if (u == null) throw new UnauthorizedAccessException("Please log in first.");
        if (!u.hasPermission(feature)) {      // polymorphic: Admin overrides hasPermission()
            throw new UnauthorizedAccessException("Your role (" + u.getRole().getLabel() + ") cannot access " + feature.getLabel() + ".");
        }
        return u;
    }

    protected Admin requireAdmin() throws UnauthorizedAccessException {
        User u = currentUser();
        if (!(u instanceof Admin)) {
            throw new UnauthorizedAccessException("Only administrators can perform this action.");
        }
        return (Admin) u;
    }

    /** Staff are limited to their own blood bank; admins see everything (null). */
    public Integer bankScope() {
        User u = currentUser();
        return (u instanceof HospitalStaff) ? ((HospitalStaff) u).getBankId() : null;
    }

    /** Ensures staff only modify records of their own bank. */
    protected void requireBankAccess(int bankId) throws UnauthorizedAccessException {
        Integer scope = bankScope();
        if (scope != null && scope != bankId) {
            throw new UnauthorizedAccessException("You can only manage records of your own blood bank.");
        }
    }
}
