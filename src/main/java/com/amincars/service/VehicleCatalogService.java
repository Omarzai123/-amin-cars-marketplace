package com.amincars.service;

import com.amincars.domain.vehicle.Make;
import com.amincars.domain.vehicle.VehicleModel;
import com.amincars.dto.catalog.MakeView;
import com.amincars.dto.catalog.ModelView;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.MakeRepository;
import com.amincars.repository.VehicleModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleCatalogService {

    private final MakeRepository makeRepository;
    private final VehicleModelRepository modelRepository;

    public VehicleCatalogService(MakeRepository makeRepository, VehicleModelRepository modelRepository) {
        this.makeRepository = makeRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public List<MakeView> listMakes() {
        return makeRepository.findAllByOrderByNameEnAsc().stream()
                .map(this::toMakeView)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ModelView> listModelsByMake(Long makeId) {
        if (makeId == null || makeId <= 0) {
            throw new ResourceNotFoundException("MAKE_NOT_FOUND", "Make not found");
        }
        Make make = makeRepository.findById(makeId)
                .orElseThrow(() -> new ResourceNotFoundException("MAKE_NOT_FOUND", "Make not found"));
        return modelRepository.findByMakeIdOrderByNameEnAsc(make.getId()).stream()
                .map(this::toModelView)
                .toList();
    }

    private MakeView toMakeView(Make make) {
        return new MakeView(make.getId(), make.getCode(), make.getNameEn(), make.getNamePs(), make.getNameFa());
    }

    private ModelView toModelView(VehicleModel model) {
        return new ModelView(model.getId(), model.getMake().getId(), model.getCode(),
                model.getNameEn(), model.getNamePs(), model.getNameFa());
    }
}