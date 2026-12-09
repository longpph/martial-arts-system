package com.martialartssystem.service.catalog;

import com.martialartssystem.dto.catalog.BeltRankForm;
import com.martialartssystem.model.catalog.BeltRank;

import java.util.List;

public interface BeltRankService {

    List<BeltRank> findAll(Long martialArtId);

    BeltRank findById(Long id);

    BeltRankForm buildEditForm(Long id);

    BeltRank create(BeltRankForm form);

    BeltRank update(Long id, BeltRankForm form);

    void delete(Long id);

    List<BeltRank> reorder(Long martialArtId, List<Long> orderedIds);
}
