package com.martialartssystem.service.catalog.impl;

import com.martialartssystem.dto.catalog.TrainingRoomForm;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.catalog.TrainingRoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class TrainingRoomServiceImpl implements TrainingRoomService {

    private static final Set<MartialClassStatus> ACTIVE_CLASS_STATUSES =
            EnumSet.of(MartialClassStatus.DRAFT, MartialClassStatus.OPEN, MartialClassStatus.IN_PROGRESS);
    private static final Set<PrivateSessionStatus> ACTIVE_PRIVATE_STATUSES =
            EnumSet.of(PrivateSessionStatus.AWAITING_PAYMENT, PrivateSessionStatus.CONFIRMED);

    private final TrainingRoomRepository trainingRoomRepository;
    private final MartialClassRepository martialClassRepository;
    private final ClassSessionRepository classSessionRepository;
    private final PrivateSessionRepository privateSessionRepository;

    public TrainingRoomServiceImpl(
            TrainingRoomRepository trainingRoomRepository,
            MartialClassRepository martialClassRepository,
            ClassSessionRepository classSessionRepository,
            PrivateSessionRepository privateSessionRepository
    ) {
        this.trainingRoomRepository = trainingRoomRepository;
        this.martialClassRepository = martialClassRepository;
        this.classSessionRepository = classSessionRepository;
        this.privateSessionRepository = privateSessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingRoom> findAll() {
        return trainingRoomRepository.findAllByOrderByCodeAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingRoom> findActiveRooms() {
        return trainingRoomRepository.findAllByOrderByCodeAsc().stream()
                .filter(room -> room.getStatus() == RoomStatus.ACTIVE)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingRoom> findActiveGroupRooms() {
        return trainingRoomRepository.findByStatusAndRoomTypeNotOrderByCodeAsc(
                RoomStatus.ACTIVE, RoomType.PRIVATE_ZONE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingRoom> findActivePrivateRooms() {
        return trainingRoomRepository.findByStatusAndRoomTypeOrderByCodeAsc(
                RoomStatus.ACTIVE, RoomType.PRIVATE_ZONE);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingRoom findById(Long id) {
        return trainingRoomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Phòng tập", id));
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingRoomForm buildEditForm(Long id) {
        TrainingRoom room = findById(id);
        TrainingRoomForm form = new TrainingRoomForm();
        form.setCode(room.getCode());
        form.setName(room.getName());
        form.setRoomType(room.getRoomType());
        form.setMaxCapacity(room.getMaxCapacity());
        form.setEquipmentNotes(room.getEquipmentNotes());
        form.setStatus(room.getStatus());
        return form;
    }

    @Override
    @Transactional
    public TrainingRoom create(TrainingRoomForm form) {
        String code = form.getCode().trim().toUpperCase();
        if (trainingRoomRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã phòng tập '" + code + "' đã tồn tại.");
        }

        TrainingRoom room = new TrainingRoom(code, form.getName().trim(), form.getRoomType(), form.getMaxCapacity());
        room.setEquipmentNotes(blankToNull(form.getEquipmentNotes()));
        room.setStatus(form.getStatus());
        return trainingRoomRepository.save(room);
    }

    @Override
    @Transactional
    public TrainingRoom update(Long id, TrainingRoomForm form) {
        TrainingRoom existing = findById(id);
        String code = form.getCode().trim().toUpperCase();
        if (trainingRoomRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã phòng tập '" + code + "' đã tồn tại.");
        }

        // ADR-019: Không cho đổi phân loại phòng giữa lớp nhóm và kèm riêng 1-1 khi đang có lịch/lớp sử dụng
        boolean wasPrivateZone = existing.getRoomType() == RoomType.PRIVATE_ZONE;
        boolean willBePrivateZone = form.getRoomType() == RoomType.PRIVATE_ZONE;
        if (!wasPrivateZone && willBePrivateZone) {
            if (martialClassRepository.existsByRoomIdAndStatusIn(id, ACTIVE_CLASS_STATUSES)
                    || classSessionRepository.existsByRoomIdAndStatus(id, ClassSessionStatus.SCHEDULED)) {
                throw new BusinessRuleException(
                        "ROOM_IN_USE_BY_GROUP_CLASS",
                        "Không thể đổi phòng sang khu Kèm riêng 1-1 vì đang có lớp nhóm hoặc buổi học cố định sử dụng."
                );
            }
        }
        if (wasPrivateZone && !willBePrivateZone) {
            if (privateSessionRepository.existsByRoomIdAndStatusIn(id, ACTIVE_PRIVATE_STATUSES)) {
                throw new BusinessRuleException(
                        "ROOM_IN_USE_BY_PRIVATE_SESSION",
                        "Không thể đổi khu Kèm riêng 1-1 sang sàn lớp nhóm vì đang có buổi kèm riêng 1-1 đã xếp lịch."
                );
            }
        }
        if (form.getMaxCapacity() != null
                && martialClassRepository.existsByRoomIdAndStatusInAndMaxStudentsGreaterThan(
                id, ACTIVE_CLASS_STATUSES, form.getMaxCapacity())) {
            throw new BusinessRuleException(
                    "ROOM_CAPACITY_BELOW_CLASS_LIMIT",
                    "Sức chứa mới (" + form.getMaxCapacity()
                            + ") nhỏ hơn sĩ số tối đa của một lớp nhóm đang sử dụng phòng tập này."
            );
        }

        existing.setCode(code);
        existing.setName(form.getName().trim());
        existing.setRoomType(form.getRoomType());
        existing.setMaxCapacity(form.getMaxCapacity());
        existing.setEquipmentNotes(blankToNull(form.getEquipmentNotes()));
        existing.setStatus(form.getStatus());
        return trainingRoomRepository.save(existing);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
