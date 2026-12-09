package com.martialartssystem.service.finance.impl;

import com.martialartssystem.dto.finance.TuitionPackageForm;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.service.finance.TuitionPackageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TuitionPackageServiceImpl implements TuitionPackageService {

    private final TuitionPackageRepository tuitionPackageRepository;
    private final MartialArtRepository martialArtRepository;

    public TuitionPackageServiceImpl(
            TuitionPackageRepository tuitionPackageRepository,
            MartialArtRepository martialArtRepository
    ) {
        this.tuitionPackageRepository = tuitionPackageRepository;
        this.martialArtRepository = martialArtRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TuitionPackage> findAll() {
        return tuitionPackageRepository.findAllWithMartialArt();
    }

    @Override
    @Transactional(readOnly = true)
    public TuitionPackage findById(Long id) {
        return tuitionPackageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gói học phí", id));
    }

    @Override
    @Transactional(readOnly = true)
    public TuitionPackageForm buildEditForm(Long id) {
        TuitionPackage pkg = findById(id);
        TuitionPackageForm form = new TuitionPackageForm();
        form.setCode(pkg.getCode());
        form.setName(pkg.getName());
        form.setMartialArtId(pkg.getMartialArt() != null ? pkg.getMartialArt().getId() : null);
        form.setPackageType(pkg.getPackageType());
        form.setDurationDays(pkg.getDurationDays());
        form.setTotalSessions(pkg.getTotalSessions());
        form.setPrice(pkg.getPrice());
        form.setDescription(pkg.getDescription());
        form.setActive(pkg.isActive());
        return form;
    }

    @Override
    @Transactional
    public TuitionPackage create(TuitionPackageForm form) {
        String code = form.getCode().trim().toUpperCase();
        if (tuitionPackageRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã gói học '" + code + "' đã tồn tại.");
        }
        validatePackageTypeRules(form);
        MartialArt art = resolveMartialArt(form.getMartialArtId());

        TuitionPackage pkg = new TuitionPackage(code, form.getName().trim(), form.getPackageType(), form.getPrice());
        pkg.setMartialArt(art);
        pkg.setDurationDays(form.getDurationDays());
        pkg.setTotalSessions(form.getTotalSessions());
        pkg.setDescription(blankToNull(form.getDescription()));
        pkg.setActive(form.isActive());
        return tuitionPackageRepository.save(pkg);
    }

    @Override
    @Transactional
    public TuitionPackage update(Long id, TuitionPackageForm form) {
        TuitionPackage existing = findById(id);
        String code = form.getCode().trim().toUpperCase();
        if (tuitionPackageRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new BusinessRuleException("CODE_EXISTS", "Mã gói học '" + code + "' đã tồn tại.");
        }
        validatePackageTypeRules(form);
        MartialArt art = resolveMartialArt(form.getMartialArtId());

        existing.setCode(code);
        existing.setName(form.getName().trim());
        existing.setMartialArt(art);
        existing.setPackageType(form.getPackageType());
        existing.setDurationDays(form.getDurationDays());
        existing.setTotalSessions(form.getTotalSessions());
        existing.setPrice(form.getPrice());
        existing.setDescription(blankToNull(form.getDescription()));
        existing.setActive(form.isActive());
        return tuitionPackageRepository.save(existing);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        TuitionPackage existing = findById(id);
        existing.setActive(!existing.isActive());
        tuitionPackageRepository.save(existing);
    }

    private void validatePackageTypeRules(TuitionPackageForm form) {
        if ((form.getPackageType() == PackageType.GROUP_MONTHLY || form.getPackageType() == PackageType.GROUP_COURSE)
                && (form.getDurationDays() == null || form.getDurationDays() <= 0)) {
            throw new BusinessRuleException("DURATION_REQUIRED",
                    "Gói lớp nhóm bắt buộc có thời hạn lớn hơn 0 ngày.");
        }
        if (form.getPackageType() == PackageType.PRIVATE_1ON1
                && (form.getTotalSessions() == null || form.getTotalSessions() <= 0)) {
            throw new BusinessRuleException("SESSIONS_REQUIRED",
                    "Gói kèm riêng 1-1 bắt buộc có tổng số buổi lớn hơn 0.");
        }
    }

    private MartialArt resolveMartialArt(Long martialArtId) {
        if (martialArtId == null) {
            return null;
        }
        return martialArtRepository.findById(martialArtId)
                .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", martialArtId));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
