package com.martialartssystem.repository.iam;

import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.iam.UserRoleId;
import com.martialartssystem.enums.RoleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    List<UserRole> findByIdUserId(Long userId);

    boolean existsByIdUserIdAndRoleCode(Long userId, RoleCode roleCode);

    void deleteByIdUserIdAndRoleId(Long userId, Long roleId);

    @Query("SELECT ur FROM UserRole ur JOIN FETCH ur.role WHERE ur.id.userId = :userId")
    List<UserRole> findByUserIdWithRole(@Param("userId") Long userId);
}
