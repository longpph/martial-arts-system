package com.martialartssystem.service.finance;

import com.martialartssystem.dto.finance.TuitionPackageForm;
import com.martialartssystem.model.finance.TuitionPackage;

import java.util.List;

public interface TuitionPackageService {

    List<TuitionPackage> findAll();

    TuitionPackage findById(Long id);

    TuitionPackageForm buildEditForm(Long id);

    TuitionPackage create(TuitionPackageForm form);

    TuitionPackage update(Long id, TuitionPackageForm form);

    void toggleActive(Long id);
}
