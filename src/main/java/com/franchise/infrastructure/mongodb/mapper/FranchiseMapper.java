package com.franchise.infrastructure.mongodb.mapper;

import com.franchise.domain.model.Franchise;
import com.franchise.infrastructure.mongodb.document.FranchiseDocument;
import org.springframework.stereotype.Component;

@Component
public class FranchiseMapper {

    // Convierte la franquicia del dominio al documento de Mongo.
    public FranchiseDocument toDocument(Franchise franchise) {
        return new FranchiseDocument(franchise.id(), franchise.name());
    }

    // Convierte el documento de Mongo al modelo de dominio.
    public Franchise toDomain(FranchiseDocument document) {
        return new Franchise(document.id(), document.name());
    }
}
