package com.martialartssystem.service.catalog;

import com.martialartssystem.dto.catalog.MartialArtForm;
import com.martialartssystem.model.catalog.MartialArt;

import java.util.List;

public interface MartialArtService {

    List<MartialArt> findAll();

    List<MartialArt> findActiveWithBeltSystem();

    MartialArt findById(Long id);

    MartialArtForm buildEditForm(Long id);

    MartialArt create(MartialArtForm form);

    MartialArt update(Long id, MartialArtForm form);

    void toggleActive(Long id);
}
