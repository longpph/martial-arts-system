package com.martialartssystem.service.catalog.impl;

import com.martialartssystem.dto.catalog.MartialArtForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.service.catalog.MartialArtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MartialArtServiceImpl implements MartialArtService {

    private final MartialArtRepository martialArtRepository;
    private final BeltRankRepository beltRankRepository;

    public MartialArtServiceImpl(
            MartialArtRepository martialArtRepository,
            BeltRankRepository beltRankRepository
    ) {
        this.martialArtRepository = martialArtRepository;
        this.beltRankRepository = beltRankRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MartialArt> findAll() {
        return martialArtRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MartialArt> findActiveWithBeltSystem() {
        return martialArtRepository.findByHasBeltSystemTrueAndActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public MartialArt findById(Long id) {
        return martialArtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", id));
    }

    @Override
    @Transactional(readOnly = true)
    public MartialArtForm buildEditForm(Long id) {
        MartialArt art = findById(id);
        MartialArtForm form = new MartialArtForm();
        form.setCode(art.getCode());
        form.setName(art.getName());
        form.setHasBeltSystem(art.isHasBeltSystem());
        form.setDescription(art.getDescription());
        form.setImageUrl(art.getImageUrl());
        form.setActive(art.isActive());
        return form;
    }

    @Override
    @Transactional
    public MartialArt create(MartialArtForm form) {
        String code = form.getCode().trim().toUpperCase();
        String name = form.getName().trim();

        if (martialArtRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã bộ môn '" + code + "' đã tồn tại.");
        }
        if (martialArtRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("NAME_EXISTS", "Tên bộ môn '" + name + "' đã tồn tại.");
        }

        MartialArt art = new MartialArt(code, name, form.isHasBeltSystem());
        art.setDescription(blankToNull(form.getDescription()));
        art.setImageUrl(blankToNull(form.getImageUrl()));
        art.setActive(form.isActive());
        return martialArtRepository.save(art);
    }

    @Override
    @Transactional
    public MartialArt update(Long id, MartialArtForm form) {
        MartialArt existing = findById(id);
        String code = form.getCode().trim().toUpperCase();
        String name = form.getName().trim();

        if (martialArtRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã bộ môn '" + code + "' đã tồn tại.");
        }
        if (martialArtRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessRuleException("NAME_EXISTS", "Tên bộ môn '" + name + "' đã tồn tại.");
        }
        if (existing.isHasBeltSystem() && !form.isHasBeltSystem()
                && !beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(id).isEmpty()) {
            throw new BusinessRuleException("BELT_RANKS_EXIST",
                    "Không thể tắt hệ thống đai vì bộ môn này đã có cấp đai được cấu hình.");
        }

        existing.setCode(code);
        existing.setName(name);
        existing.setHasBeltSystem(form.isHasBeltSystem());
        existing.setDescription(blankToNull(form.getDescription()));
        existing.setImageUrl(blankToNull(form.getImageUrl()));
        existing.setActive(form.isActive());
        return martialArtRepository.save(existing);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        MartialArt existing = findById(id);
        existing.setActive(!existing.isActive());
        martialArtRepository.save(existing);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
