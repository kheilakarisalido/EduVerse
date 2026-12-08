package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Profile details and preferences shown on the Settings page. One row per user. */
@Entity
@Table(name = "user_settings")
public class UserSettings {

    // Same value as users.userid (not generated).
    @Id
    @Column(name = "userid")
    private Long userid;

    @Column(name = "first_name", length = 80)
    private String firstName;

    @Column(name = "last_name", length = 80)
    private String lastName;

    @Column(name = "mobile_number", length = 32)
    private String mobileNumber;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "school_id", length = 40)
    private String schoolId;

    @Column(name = "address", columnDefinition = "text")
    private String address;

    @Column(name = "avatar_url", columnDefinition = "text")
    private String avatarUrl;

    @Column(name = "login_alerts", nullable = false)
    private boolean loginAlerts = true;

    @Column(name = "notifications_enabled", nullable = false)
    private boolean notificationsEnabled = true;

    @Column(name = "do_not_disturb", nullable = false)
    private boolean doNotDisturb = false;

    @Column(name = "dnd_start", length = 5)
    private String dndStart = "22:00";

    @Column(name = "dnd_end", length = 5)
    private String dndEnd = "07:00";

    @Column(name = "updated_at")
    private Instant updatedAt;

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getSchoolId() { return schoolId; }
    public void setSchoolId(String schoolId) { this.schoolId = schoolId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public boolean isLoginAlerts() { return loginAlerts; }
    public void setLoginAlerts(boolean loginAlerts) { this.loginAlerts = loginAlerts; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public boolean isDoNotDisturb() { return doNotDisturb; }
    public void setDoNotDisturb(boolean doNotDisturb) { this.doNotDisturb = doNotDisturb; }

    public String getDndStart() { return dndStart; }
    public void setDndStart(String dndStart) { this.dndStart = dndStart; }

    public String getDndEnd() { return dndEnd; }
    public void setDndEnd(String dndEnd) { this.dndEnd = dndEnd; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
