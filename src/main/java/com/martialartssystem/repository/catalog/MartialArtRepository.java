package com.martialartssystem.repository.catalog;

import com.martialartssystem.model.catalog.MartialArt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MartialArtRepository extends JpaRepository<MartialArt, Long> {

    Optional<MartialArt> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<MartialArt> findByActiveTrueOrderByNameAsc();

    List<MartialArt> findAllByOrderByNameAsc();

    List<MartialArt> findByHasBeltSystemTrueAndActiveTrueOrderByNameAsc();
}
