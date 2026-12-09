package com.martialartssystem.service.catalog;

import com.martialartssystem.dto.catalog.TrainingRoomForm;
import com.martialartssystem.model.catalog.TrainingRoom;

import java.util.List;

public interface TrainingRoomService {

    List<TrainingRoom> findAll();

    List<TrainingRoom> findActiveRooms();

    List<TrainingRoom> findActiveGroupRooms();

    List<TrainingRoom> findActivePrivateRooms();

    TrainingRoom findById(Long id);

    TrainingRoomForm buildEditForm(Long id);

    TrainingRoom create(TrainingRoomForm form);

    TrainingRoom update(Long id, TrainingRoomForm form);
}
