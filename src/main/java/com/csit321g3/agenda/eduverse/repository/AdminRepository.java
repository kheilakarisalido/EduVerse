package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Admin;
import com.csit321g3.agenda.eduverse.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    /** Every account with the ADMINISTRATOR role, whether stored as an Admin or a promoted Student. */
    @Query("select u from User u where upper(u.role) = 'ADMINISTRATOR' order by u.createdAt desc")
    List<User> findAllAdministrators();
}
