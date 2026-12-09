package com.martialartssystem.repository.catalog;

import com.martialartssystem.model.catalog.BeltRank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BeltRankRepository extends JpaRepository<BeltRank, Long> {

    List<BeltRank> findByMartialArtIdOrderByLevelOrderAsc(Long martialArtId);

    @Query("""
            SELECT br FROM BeltRank br
            JOIN FETCH br.martialArt
            WHERE br.martialArt.id = :martialArtId
            ORDER BY br.levelOrder ASC
            """)
    List<BeltRank> findByMartialArtIdWithMartialArt(@Param("martialArtId") Long martialArtId);

    @Query("""
            SELECT br FROM BeltRank br
            JOIN FETCH br.martialArt
            ORDER BY br.martialArt.name ASC, br.levelOrder ASC
            """)
    List<BeltRank> findAllWithMartialArt();

    Optional<BeltRank> findByMartialArtIdAndLevelOrder(Long martialArtId, int levelOrder);

    boolean existsByMartialArtIdAndLevelOrder(Long martialArtId, int levelOrder);

    boolean existsByMartialArtIdAndLevelOrderAndIdNot(Long martialArtId, int levelOrder, Long id);
}
