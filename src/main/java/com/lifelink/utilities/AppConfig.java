package com.lifelink.utilities;

/**
 * Application-wide FINAL configuration values.
 * The class is final and has a private constructor so it can never be instantiated
 * or extended — it only holds constants.
 */
public final class AppConfig {

    private AppConfig() { }

    public static final String APP_NAME = "LIFE-LINK";
    public static final String APP_TAGLINE = "Smart Blood Donation & Emergency Blood Bank Management System";
    public static final String VERSION = "1.0.0";

    /** Default low-stock threshold (units) when no per-group threshold is configured. */
    public static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;

    /** Units expiring within this many days trigger an expiry alert. */
    public static final int EXPIRY_ALERT_DAYS = 7;

    /** Default shelf life used to pre-fill expiry dates for whole blood (configurable per unit). */
    public static final int DEFAULT_SHELF_LIFE_DAYS = 35;

    /** Interval used for donation reminders. Not a medical rule — staff decide eligibility. */
    public static final int DONATION_INTERVAL_DAYS = 90;

    public static final int MIN_DONATION_VOLUME_ML = 300;
    public static final int MAX_DONATION_VOLUME_ML = 500;
    public static final int DEFAULT_DONATION_VOLUME_ML = 450;

    public static final int MAX_UNITS_PER_REQUEST = 20;

    /** Background expiry monitor period. */
    public static final int EXPIRY_CHECK_INTERVAL_SECONDS = 60;

    /** How often the notification bell refreshes. */
    public static final int NOTIFICATION_REFRESH_MS = 15000;

    public static final String DB_CONFIG_FILE = "config/db.properties";
    public static final String EXPORT_DIR = "exports";
    public static final String BACKUP_DIR = "backups";

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    public static final String DISPLAY_DATE_PATTERN = "dd MMM yyyy";

    public static final String CONTACT_EMAIL = "support@lifelink.demo";
    public static final String CONTACT_PHONE = "+91 00000 00000 (demo)";

    public static final String MEDICAL_DISCLAIMER =
            "Blood-group compatibility shown here is preliminary information only. Cross-matching, "
            + "screening, allocation and transfusion decisions must be made by authorised medical professionals.";

    public static final String SIMULATION_NOTICE =
            "LIFE-LINK is an academic demonstration. Hospitals, blood banks, donors and notifications "
            + "are simulated; no real hospitals, SMS or e-mail services are connected.";
}
