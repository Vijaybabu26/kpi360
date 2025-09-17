package com.kpi360.repository;

import com.kpi360.model.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {

    // Find an AuthSession by its token
    Optional<AuthSession> findByAuthtoken(String authtoken);

    // Find an AuthSession by employee ID and token type
//    Optional<AuthSession> findByAuthemployee_EmpIdAndAuthtokenType(Long empId, String authtokenType);
    
//    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AuthSession a WHERE a.authemployee.empId = :empId AND a.authtokenType = :tokenType")
    Optional<AuthSession> findByAuthemployee_EmpIdAndAuthtokenType(@Param("empId") Long empId, @Param("tokenType") String tokenType);

    // Delete AuthSession records by employee ID and token type
    @Modifying
    @Query("DELETE FROM AuthSession a WHERE a.authemployee.empId = :empId AND a.authtokenType = :tokenType")
    void deleteByAuthemployee_EmpIdAndAuthtokenType(@Param("empId") Long empId, @Param("tokenType") String tokenType);

    // Find all AuthSession records for an employee
    List<AuthSession> findAllByAuthemployee_EmpId(Long empId);

    // Delete expired AuthSession records
    @Modifying
    @Query("DELETE FROM AuthSession a WHERE a.authexpiresOn < :currentTime")
    void deleteByAuthexpiresOnBefore(@Param("currentTime") LocalDateTime currentTime);
}