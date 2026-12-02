package org.sistemagestion.backend.service.sale;

import org.sistemagestion.backend.dto.sales.SaleRequestDto;
import org.sistemagestion.backend.dto.sales.SaleResponseDto;

public interface ISaleService {

    SaleResponseDto createSale(SaleRequestDto request);
    SaleResponseDto getSaleById(Long id);
    SaleResponseDto updateSale(Long id, SaleRequestDto request);
    void deleteSaleById(Long id);
}
