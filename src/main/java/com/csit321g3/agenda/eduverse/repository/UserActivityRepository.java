package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.UserActivity;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    /** Records that the user with this email was active on the given day (no-op if already recorded). */
    @Transactional
    @Modifying
    @Query(value = """
            insert into user_activity (userid, activity_date)
            select u.userid, :day from users u where lower(u.email) = lower(:email)
            on conflict (userid, activity_date) do nothing
            """, nativeQuery = true)
    void recordActivity(String email, LocalDate day);

    /** Distinct students active between the two dates, inclusive. */
    @Query(value = """
            select count(distinct a.userid)
            from user_activity a
            join student s on s.userid = a.userid
            where a.activity_date between :fromDay and :toDay
            """, nativeQuery = true)
    long countActiveStudents(LocalDate fromDay, LocalDate toDay);
}
