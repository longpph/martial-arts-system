package com.martialartssystem.repository.catalog;

import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.model.catalog.TrainingRoom;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainingRoomRepository extends JpaRepository<TrainingRoom, Long> {

    Optional<TrainingRoom> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    List<TrainingRoom> findByStatusOrderByNameAsc(RoomStatus status);

    List<TrainingRoom> findByStatusAndRoomTypeOrderByCodeAsc(RoomStatus status, RoomType roomType);

    List<TrainingRoom> findByStatusAndRoomTypeNotOrderByCodeAsc(RoomStatus status, RoomType roomType);

    List<TrainingRoom> findAllByOrderByCodeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM TrainingRoom r WHERE r.id = :id")
    Optional<TrainingRoom> findByIdForUpdate(@Param("id") Long id);
}
