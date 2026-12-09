package com.martialartssystem.service.catalog.impl;

import com.martialartssystem.dto.catalog.BeltRankForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.catalog.BeltRankService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BeltRankServiceImpl implements BeltRankService {

    private static final int TEMP_LEVEL_OFFSET = 100_000;

    private final BeltRankRepository beltRankRepository;
    private final MartialArtRepository martialArtRepository;
    private final UserBeltRepository userBeltRepository;
    private final MartialClassRepository martialClassRepository;
    private final BeltPromotionRepository beltPromotionRepository;

    public BeltRankServiceImpl(
            BeltRankRepository beltRankRepository,
            MartialArtRepository martialArtRepository,
            UserBeltRepository userBeltRepository,
            MartialClassRepository martialClassRepository,
            BeltPromotionRepository beltPromotionRepository
    ) {
        this.beltRankRepository = beltRankRepository;
        this.martialArtRepository = martialArtRepository;
        this.userBeltRepository = userBeltRepository;
        this.martialClassRepository = martialClassRepository;
        this.beltPromotionRepository = beltPromotionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeltRank> findAll(Long martialArtId) {
        if (martialArtId != null) {
            return beltRankRepository.findByMartialArtIdWithMartialArt(martialArtId);
        }
        return beltRankRepository.findAllWithMartialArt();
    }

    @Override
    @Transactional(readOnly = true)
    public BeltRank findById(Long id) {
        return beltRankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cấp đai", id));
    }

    @Override
    @Transactional(readOnly = true)
    public BeltRankForm buildEditForm(Long id) {
        BeltRank rank = findById(id);
        BeltRankForm form = new BeltRankForm();
        form.setMartialArtId(rank.getMartialArt().getId());
        form.setName(rank.getName());
        form.setColorHex(rank.getColorHex());
        form.setLevelOrder(rank.getLevelOrder());
        form.setMinSessionsRequired(rank.getMinSessionsRequired());
        form.setMinMonthsRequired(rank.getMinMonthsRequired());
        form.setDescription(rank.getDescription());
        return form;
    }

    @Override
    @Transactional
    public BeltRank create(BeltRankForm form) {
        MartialArt art = validateMartialArtSupportsBelt(form.getMartialArtId());
        List<BeltRank> existingRanks = new ArrayList<>(
                beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId()));
        int nextLevel = existingRanks.size() + 1;

        BeltRank rank = new BeltRank(art, form.getName().trim(), blankToNull(form.getColorHex()), nextLevel);
        rank.setMinSessionsRequired(form.getMinSessionsRequired());
        rank.setMinMonthsRequired(form.getMinMonthsRequired());
        rank.setDescription(blankToNull(form.getDescription()));
        BeltRank saved = beltRankRepository.saveAndFlush(rank);

        if (form.getLevelOrder() != null && form.getLevelOrder() >= 1 && form.getLevelOrder() < nextLevel) {
            int targetIdx = form.getLevelOrder() - 1;
            existingRanks.add(targetIdx, saved);
            reindexContiguous(existingRanks);
        }
        return saved;
    }

    @Override
    @Transactional
    public BeltRank update(Long id, BeltRankForm form) {
        BeltRank existing = findById(id);
        MartialArt art = validateMartialArtSupportsBelt(form.getMartialArtId());
        Long oldArtId = existing.getMartialArt().getId();
        boolean changingArt = !oldArtId.equals(art.getId());

        if (changingArt
                && (userBeltRepository.existsByBeltRankId(id)
                || martialClassRepository.existsByMinBeltRankIdOrMaxBeltRankId(id, id)
                || beltPromotionRepository.existsByCurrentBeltRankIdOrTargetBeltRankId(id, id))) {
            throw new BusinessRuleException(
                    "BELT_RANK_IN_USE",
                    "Không thể chuyển cấp đai này sang bộ môn khác vì đã có học viên/HLV, lớp học hoặc hồ sơ lên đai tham chiếu."
            );
        }

        existing.setName(form.getName().trim());
        existing.setColorHex(blankToNull(form.getColorHex()));
        existing.setMinSessionsRequired(form.getMinSessionsRequired());
        existing.setMinMonthsRequired(form.getMinMonthsRequired());
        existing.setDescription(blankToNull(form.getDescription()));

        if (changingArt) {
            List<BeltRank> targetArtRanks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
            existing.setMartialArt(art);
            existing.setLevelOrder(targetArtRanks.size() + 1);
            beltRankRepository.saveAndFlush(existing);

            List<BeltRank> remainingOldRanks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(oldArtId);
            reindexContiguous(remainingOldRanks);
            return existing;
        }

        return beltRankRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        BeltRank existing = findById(id);
        if (userBeltRepository.existsByBeltRankId(id)
                || martialClassRepository.existsByMinBeltRankIdOrMaxBeltRankId(id, id)
                || beltPromotionRepository.existsByCurrentBeltRankIdOrTargetBeltRankId(id, id)) {
            throw new BusinessRuleException(
                    "BELT_RANK_IN_USE",
                    "Không thể xóa cấp đai '" + existing.getName()
                            + "' vì đã có học viên/HLV, lớp học hoặc hồ sơ lên đai đang tham chiếu."
            );
        }

        Long martialArtId = existing.getMartialArt().getId();
        beltRankRepository.delete(existing);
        beltRankRepository.flush();

        List<BeltRank> remaining = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(martialArtId);
        reindexContiguous(remaining);
    }

    @Override
    @Transactional
    public List<BeltRank> reorder(Long martialArtId, List<Long> orderedIds) {
        validateMartialArtSupportsBelt(martialArtId);
        List<BeltRank> currentRanks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(martialArtId);
        if (currentRanks.isEmpty() || orderedIds == null || orderedIds.isEmpty()) {
            return currentRanks;
        }

        Map<Long, BeltRank> byId = new LinkedHashMap<>();
        for (BeltRank rank : currentRanks) {
            byId.put(rank.getId(), rank);
        }

        List<BeltRank> reordered = new ArrayList<>(currentRanks.size());
        for (Long rankId : orderedIds) {
            BeltRank matched = byId.remove(rankId);
            if (matched != null) {
                reordered.add(matched);
            }
        }
        reordered.addAll(byId.values());

        reindexContiguous(reordered);
        return reordered;
    }

    private void reindexContiguous(List<BeltRank> orderedRanks) {
        if (orderedRanks.isEmpty()) {
            return;
        }
        for (int i = 0; i < orderedRanks.size(); i++) {
            orderedRanks.get(i).setLevelOrder(TEMP_LEVEL_OFFSET + i + 1);
        }
        beltRankRepository.saveAllAndFlush(orderedRanks);

        for (int i = 0; i < orderedRanks.size(); i++) {
            orderedRanks.get(i).setLevelOrder(i + 1);
        }
        beltRankRepository.saveAllAndFlush(orderedRanks);
    }

    private MartialArt validateMartialArtSupportsBelt(Long martialArtId) {
        MartialArt art = martialArtRepository.findById(martialArtId)
                .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", martialArtId));
        if (!art.isHasBeltSystem()) {
            throw new BusinessRuleException("NO_BELT_SYSTEM",
                    "Bộ môn '" + art.getName() + "' không sử dụng hệ thống thang đai.");
        }
        return art;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
