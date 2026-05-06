package com.franchise.application.product;

import static com.franchise.application.common.FieldValidator.cleanId;
import static com.franchise.application.common.FieldValidator.cleanName;

import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Product;
import com.franchise.domain.port.FranchiseRepositoryPort;
import com.franchise.domain.port.ProductRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductUseCase {

    private final FranchiseRepositoryPort franchiseRepository;
    private final ProductRepositoryPort productRepository;

    public ProductUseCase(FranchiseRepositoryPort franchiseRepository, ProductRepositoryPort productRepository) {
        this.franchiseRepository = franchiseRepository;
        this.productRepository = productRepository;
    }

    // Crea un producto maestro dentro de una franquicia.
    public Mono<Product> createProduct(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanProductName = cleanName(name);

            return ensureFranchiseExists(cleanFranchiseId)
                    .then(ensureProductNameIsFree(cleanFranchiseId, cleanProductName, null))
                    .then(productRepository.save(new Product(newId(), cleanFranchiseId, cleanProductName)));
        });
    }

    // Lista los productos maestros de una franquicia.
    public Flux<Product> findProductsByFranchise(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");

            return ensureFranchiseExists(cleanFranchiseId)
                    .thenMany(productRepository.findByFranchiseId(cleanFranchiseId));
        });
    }

    // Cambia el nombre de un producto maestro.
    public Mono<Product> updateProductName(String franchiseId, String productId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");
            String cleanProductName = cleanName(name);

            return ensureFranchiseExists(cleanFranchiseId)
                    .then(findProduct(cleanProductId, cleanFranchiseId))
                    .flatMap(product -> ensureProductNameIsFree(cleanFranchiseId, cleanProductName, product.id())
                            .then(productRepository.save(new Product(product.id(), product.franchiseId(), cleanProductName))));
        });
    }

    // Verifica que la franquicia exista.
    private Mono<Void> ensureFranchiseExists(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franquicia no encontrada")))
                .then();
    }

    // Busca el producto dentro de la franquicia.
    private Mono<Product> findProduct(String productId, String franchiseId) {
        return productRepository.findByIdAndFranchiseId(productId, franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado")));
    }

    // Evita productos duplicados por nombre dentro de la misma franquicia.
    private Mono<Void> ensureProductNameIsFree(String franchiseId, String name, String currentProductId) {
        return productRepository.findByFranchiseIdAndNameIgnoreCase(franchiseId, name)
                .filter(product -> !product.id().equals(currentProductId))
                .flatMap(product -> Mono.error(new BadRequestException("El nombre del producto ya existe en esta franquicia")))
                .then();
    }

    // Genera ids simples para registros nuevos.
    private String newId() {
        return UUID.randomUUID().toString();
    }
}
