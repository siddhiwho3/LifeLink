package com.lifelink.controller;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Gender;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Donor;
import com.lifelink.model.User;
import com.lifelink.service.AuthService;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.time.LocalDate;

/** Login, logout and donor registration. */
public class AuthController extends BaseController {

    private final AuthService authService = new AuthService();

    public User login(String login, String password) throws LifeLinkException {
        Validator.requireText(login, "Username or e-mail");
        if (password == null || password.isEmpty()) throw new ValidationException("Password is required.");
        return authService.login(login, password);
    }

    public void logout() {
        authService.logout();
    }

    /** Validates every registration field, then registers the donor. */
    public Donor registerDonor(String fullName, String username, String email, String phone,
                               String password, String confirm, LocalDate dob, Gender gender,
                               String bloodGroupLabel, String address, String city,
                               LocalDate lastDonation, boolean available, boolean consent,
                               boolean[] answers, boolean acceptedDisclaimer) throws LifeLinkException {
        Donor d = new Donor();
        d.setFullName(Validator.validateName(fullName, "Full name"));
        d.setUsername(Validator.validateUsername(username));
        d.setEmail(Validator.validateEmail(email));
        d.setPhone(Validator.validatePhone(phone));
        Validator.validatePassword(password, confirm);
        if (dob == null) throw new ValidationException("Date of birth is required.");
        Validator.requireNotFuture(dob, "Date of birth");
        Validator.requireSelection(gender, "a gender");
        d.setDateOfBirth(dob);
        d.setGender(gender);
        d.setBloodGroup(BloodGroup.fromLabel(bloodGroupLabel));   // InvalidBloodGroupException
        String addr = Validator.requireText(address, "Address");
        if (addr.length() > 200) throw new ValidationException("Address is too long (max 200 characters).");
        d.setAddress(addr);
        d.setCity(Validator.validateCity(city));
        if (lastDonation != null) {
            Validator.requireNotFuture(lastDonation, "Last donation date");
            if (!lastDonation.isAfter(dob)) throw new ValidationException("Last donation date must be after date of birth.");
        }
        d.setLastDonationDate(lastDonation);
        d.setAvailable(available);
        d.setContactConsent(consent);
        if (!acceptedDisclaimer) {
            throw new ValidationException("Please confirm you understand that final eligibility is decided by medical professionals.");
        }
        return authService.registerDonor(d, password, answers);
    }

    public void changePassword(String oldPw, String newPw, String confirm) throws LifeLinkException {
        User u = currentUser();
        if (u == null) throw new ValidationException("Not logged in.");
        if (StringUtils.isBlank(oldPw)) throw new ValidationException("Enter your current password.");
        authService.changePassword(u, oldPw, newPw, confirm);
    }
}
