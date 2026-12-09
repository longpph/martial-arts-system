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

import java.util.List;

@Service
public class BeltRankServiceImpl implements BeltRankService {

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
        if (beltRankRepository.existsByMartialArtIdAndLevelOrder(art.getId(), form.getLevelOrder())) {
            throw new BusinessRuleException("LEVEL_EXISTS",
                    "Thứ tự cấp đai " + form.getLevelOrder() + " đã tồn tại trong bộ môn " + art.getName() + ".");
        }

        BeltRank rank = new BeltRank(art, form.getName().trim(), blankToNull(form.getColorHex()), form.getLevelOrder());
        rank.setMinSessionsRequired(form.getMinSessionsRequired());
        rank.setMinMonthsRequired(form.getMinMonthsRequired());
        rank.setDescription(blankToNull(form.getDescription()));
        return beltRankRepository.save(rank);
    }

    @Override
    @Transactional
    public BeltRank update(Long id, BeltRankForm form) {
        BeltRank existing = findById(id);
        MartialArt art = validateMartialArtSupportsBelt(form.getMartialArtId());
        if (beltRankRepository.existsByMartialArtIdAndLevelOrderAndIdNot(art.getId(), form.getLevelOrder(), id)) {
            throw new BusinessRuleException("LEVEL_EXISTS",
                    "Thứ tự cấp đai " + form.getLevelOrder() + " đã tồn tại trong bộ môn " + art.getName() + ".");
        }
        if (!existing.getMartialArt().getId().equals(art.getId())
                && (userBeltRepository.existsByBeltRankId(id)
                || martialClassRepository.existsByMinBeltRankIdOrMaxBeltRankId(id, id)
                || beltPromotionRepository.existsByCurrentBeltRankIdOrTargetBeltRankId(id, id))) {
            throw new BusinessRuleException(
                    "BELT_RANK_IN_USE",
                    "Không thể chuyển cấp đai này sang bộ môn khác vì đã có học viên/HLV, lớp học hoặc hồ sơ lên đai tham chiếu."
            );
        }

        existing.setMartialArt(art);
        existing.setName(form.getName().trim());
        existing.setColorHex(blankToNull(form.getColorHex()));
        existing.setLevelOrder(form.getLevelOrder());
        existing.setMinSessionsRequired(form.getMinSessionsRequired());
        existing.setMinMonthsRequired(form.getMinMonthsRequired());
        existing.setDescription(blankToNull(form.getDescription()));
        return beltRankRepository.save(existing);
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
