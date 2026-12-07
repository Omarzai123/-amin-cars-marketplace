package com.amincars.dto.catalog;

public record ModelView(
        Long id,
        Long makeId,
        String code,
        String nameEn,
        String namePs,
        String nameFa
) {
}