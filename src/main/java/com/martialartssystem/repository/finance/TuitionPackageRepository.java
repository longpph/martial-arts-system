package com.martialartssystem.repository.finance;

import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.enums.PackageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TuitionPackageRepository extends JpaRepository<TuitionPackage, Long> {

    Optional<TuitionPackage> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Query("""
            SELECT tp FROM TuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            ORDER BY tp.packageType ASC, tp.price ASC
            """)
    List<TuitionPackage> findAllWithMartialArt();

    @Query("""
            SELECT tp FROM TuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            WHERE tp.active = true
            ORDER BY tp.packageType ASC, tp.price ASC
            """)
    List<TuitionPackage> findActiveWithMartialArt();

    @Query("""
            SELECT tp FROM TuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            WHERE tp.active = true AND tp.packageType = :packageType
            ORDER BY tp.price ASC
            """)
    List<TuitionPackage> findActiveByPackageTypeWithMartialArt(@Param("packageType") PackageType packageType);
}
