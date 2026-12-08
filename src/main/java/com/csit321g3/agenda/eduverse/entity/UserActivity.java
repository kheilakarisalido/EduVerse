package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/** One row per user per day they used the app; feeds the "Active Students" report. */
@Entity
@Table(
    name = "user_activity",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_activity_day",
        columnNames = {"userid", "activity_date"}
    )
)
public class UserActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_activity_id")
    private Long userActivityId;

    @Column(name = "userid", nullable = false)
    private Long userid;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    public Long getUserActivityId() { return userActivityId; }
    public void setUserActivityId(Long userActivityId) { this.userActivityId = userActivityId; }

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }
}
