package com.lifelink.model;

import com.lifelink.enums.BloodGroup;

import java.util.EnumMap;
import java.util.Map;

/** A participating (simulated) blood bank. */
public class BloodBank {

    private int bankId;
    private String name;
    private Integer hospitalId;
    private String hospitalName;
    private String address;
    private String city;
    private String phone;
    private String email;
    private String licenseNo;
    private boolean active = true;

    /** Available units per blood group (filled when needed). */
    private final Map<BloodGroup, Integer> stock = new EnumMap<>(BloodGroup.class);

    public int getTotalStock() {
        int total = 0;
        for (int v : stock.values()) total += v;
        return total;
    }

    public int getBankId() { return bankId; }
    public void setBankId(int bankId) { this.bankId = bankId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getHospitalId() { return hospitalId; }
    public void setHospitalId(Integer hospitalId) { this.hospitalId = hospitalId; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Map<BloodGroup, Integer> getStock() { return stock; }

    @Override
    public String toString() {
        return name + (city != null ? " — " + city : "");
    }
}
