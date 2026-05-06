package com.franchise.infrastructure.mongodb.mapper;

import com.franchise.domain.model.Branch;
import com.franchise.infrastructure.mongodb.document.BranchDocument;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    // Convierte la sucursal del dominio al documento de Mongo.
    public BranchDocument toDocument(Branch branch) {
        return new BranchDocument(branch.id(), branch.franchiseId(), branch.name());
    }

    // Convierte el documento de Mongo al modelo de dominio.
    public Branch toDomain(BranchDocument document) {
        return new Branch(document.id(), document.franchiseId(), document.name());
    }
}
