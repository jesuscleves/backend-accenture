package com.franchise.infrastructure.mongodb.mapper;

import com.franchise.domain.model.Product;
import com.franchise.infrastructure.mongodb.document.ProductDocument;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    // Convierte el producto del dominio al documento de Mongo.
    public ProductDocument toDocument(Product product) {
        return new ProductDocument(product.id(), product.franchiseId(), product.name());
    }

    // Convierte el documento de Mongo al modelo de dominio.
    public Product toDomain(ProductDocument document) {
        return new Product(document.id(), document.franchiseId(), document.name());
    }
}
