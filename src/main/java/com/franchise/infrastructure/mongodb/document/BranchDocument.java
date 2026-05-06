package com.franchise.infrastructure.mongodb.document;

import java.util.List;

public record BranchDocument(
        String id,
        String name,
        List<ProductDocument> products
) {
}
