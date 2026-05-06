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

    // Convierte las sucursales del negocio al formato de Mongo.
    private List<BranchDocument> toBranchDocuments(List<Branch> branches) {
        // Si Mongo recibe null, se guarda una lista vacia.
        if (branches == null) {
            return List.of();
        }

        // Cada sucursal tambien convierte sus productos.
        return branches.stream()
                .map(branch -> new BranchDocument(
                        branch.id(),
                        branch.name(),
                        toProductDocuments(branch.products())
                ))
                .toList();
    }

    // Convierte los productos del negocio al formato de Mongo.
    private List<ProductDocument> toProductDocuments(List<Product> products) {
        // Evita guardar null cuando no hay productos.
        if (products == null) {
            return List.of();
        }

        // Copia id, nombre y stock de cada producto.
        return products.stream()
                .map(product -> new ProductDocument(
                        product.id(),
                        product.name(),
                        product.stock()
                ))
                .toList();
    }

    // Convierte las sucursales de Mongo al modelo de negocio.
    private List<Branch> toBranches(List<BranchDocument> branches) {
        // Si el documento no tiene sucursales, se trabaja con lista vacia.
        if (branches == null) {
            return List.of();
        }

        // Cada sucursal vuelve con sus productos.
        return branches.stream()
                .map(branch -> new Branch(
                        branch.id(),
                        branch.name(),
                        toProducts(branch.products())
                ))
                .toList();
    }

    // Convierte los productos de Mongo al modelo de negocio.
    private List<Product> toProducts(List<ProductDocument> products) {
        // Si no hay productos, no se retorna null.
        if (products == null) {
            return List.of();
        }

        // Crea productos del dominio con los datos guardados.
        return products.stream()
                .map(product -> new Product(
                        product.id(),
                        product.name(),
                        product.stock()
                ))
                .toList();
    }
}
