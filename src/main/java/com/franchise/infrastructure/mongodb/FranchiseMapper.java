package com.franchise.infrastructure.mongodb;

import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.model.Product;
import com.franchise.infrastructure.mongodb.document.BranchDocument;
import com.franchise.infrastructure.mongodb.document.FranchiseDocument;
import com.franchise.infrastructure.mongodb.document.ProductDocument;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FranchiseMapper {

    // Convierte el modelo de negocio al formato que guarda Mongo.
    public FranchiseDocument toDocument(Franchise franchise) {
        return new FranchiseDocument(
                franchise.id(),
                franchise.name(),
                toBranchDocuments(franchise.branches())
        );
    }

    // Convierte el documento de Mongo al modelo de negocio.
    public Franchise toDomain(FranchiseDocument document) {
        return new Franchise(
                document.id(),
                document.name(),
                toBranches(document.branches())
        );
    }

    private List<BranchDocument> toBranchDocuments(List<Branch> branches) {
        if (branches == null) {
            return List.of();
        }

        return branches.stream()
                .map(branch -> new BranchDocument(
                        branch.id(),
                        branch.name(),
                        toProductDocuments(branch.products())
                ))
                .toList();
    }

    private List<ProductDocument> toProductDocuments(List<Product> products) {
        if (products == null) {
            return List.of();
        }

        return products.stream()
                .map(product -> new ProductDocument(
                        product.id(),
                        product.name(),
                        product.stock()
                ))
                .toList();
    }

    private List<Branch> toBranches(List<BranchDocument> branches) {
        if (branches == null) {
            return List.of();
        }

        return branches.stream()
                .map(branch -> new Branch(
                        branch.id(),
                        branch.name(),
                        toProducts(branch.products())
                ))
                .toList();
    }

    private List<Product> toProducts(List<ProductDocument> products) {
        if (products == null) {
            return List.of();
        }

        return products.stream()
                .map(product -> new Product(
                        product.id(),
                        product.name(),
                        product.stock()
                ))
                .toList();
    }
}
