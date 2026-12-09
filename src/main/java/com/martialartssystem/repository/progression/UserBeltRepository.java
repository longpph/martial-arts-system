package com.martialartssystem.repository.progression;

import com.martialartssystem.model.progression.UserBelt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserBeltRepository extends JpaRepository<UserBelt, Long> {

    @Query("""
            SELECT ub FROM UserBelt ub
            JOIN FETCH ub.beltRank br
            JOIN FETCH br.martialArt
            LEFT JOIN FETCH ub.beltPromotion
            WHERE ub.user.id = :userId
            ORDER BY br.martialArt.name ASC, br.levelOrder DESC
            """)
    List<UserBelt> findByUserIdWithBeltRankAndMartialArt(@Param("userId") Long userId);

    @Query("""
            SELECT ub FROM UserBelt ub
            JOIN FETCH ub.user
            JOIN FETCH ub.beltRank br
            JOIN FETCH br.martialArt
            LEFT JOIN FETCH ub.beltPromotion
            WHERE ub.id = :id
            """)
    Optional<UserBelt> findByIdWithUserAndBeltRank(@Param("id") Long id);

    @Query("""
            SELECT ub FROM UserBelt ub
            JOIN FETCH ub.beltRank br
            WHERE ub.user.id = :userId
              AND br.martialArt.id = :martialArtId
            ORDER BY br.levelOrder DESC, ub.achievedDate DESC, ub.id DESC
            """)
    List<UserBelt> findByUserIdAndMartialArtIdOrdered(
            @Param("userId") Long userId, @Param("martialArtId") Long martialArtId);

    @Query("""
            SELECT ub FROM UserBelt ub
            JOIN FETCH ub.beltRank br
            JOIN FETCH br.martialArt
            WHERE ub.user.id = :userId AND ub.current = true
            ORDER BY br.martialArt.name ASC
            """)
    List<UserBelt> findCurrentBeltsByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT ub FROM UserBelt ub
            JOIN FETCH ub.beltRank br
            WHERE ub.user.id = :userId
              AND br.martialArt.id = :martialArtId
              AND ub.current = true
            """)
    Optional<UserBelt> findCurrentByUserIdAndMartialArtId(
            @Param("userId") Long userId, @Param("martialArtId") Long martialArtId);

    boolean existsByCertificateCode(String certificateCode);

    boolean existsByBeltRankId(Long beltRankId);
}
