package com.franchise.infrastructure.rest.dto;

import com.franchise.domain.model.Branch;
import java.util.List;

public record BranchResponse(
        String id,
        String name,
        List<ProductResponse> products
) {

    public static BranchResponse from(Branch branch) {
        return new BranchResponse(
                branch.id(),
                branch.name(),
                branch.products().stream()
                        .map(ProductResponse::from)
                        .toList()
        );
    }
}
