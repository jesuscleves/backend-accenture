package com.franchise.infrastructure.rest;

import com.franchise.application.product.ProductUseCase;
import com.franchise.infrastructure.rest.dto.product.ProductDtos.ProductNameRequest;
import com.franchise.infrastructure.rest.dto.product.ProductDtos.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/products")
public class ProductController {

    // Caso de uso dedicado al documento de producto maestro.
    private final ProductUseCase useCase;

    // Spring entrega el caso de uso al crear el controlador.
    public ProductController(ProductUseCase useCase) {
        this.useCase = useCase;
    }

    // Crea un producto maestro de la franquicia.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductResponse> createProduct(
            @PathVariable String franchiseId,
            @Valid @RequestBody ProductNameRequest request
    ) {
        // El producto no guarda stock.
        return useCase.createProduct(franchiseId, request.name())
                .map(ProductResponse::from);
    }

    // Lista el catalogo maestro de productos.
    @GetMapping
    public Flux<ProductResponse> findProductsByFranchise(@PathVariable String franchiseId) {
        // La disponibilidad se consulta en el controlador de inventario.
        return useCase.findProductsByFranchise(franchiseId)
                .map(ProductResponse::from);
    }

    // Cambia el nombre de un producto maestro.
    @PatchMapping("/{productId}/name")
    public Mono<ProductResponse> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String productId,
            @Valid @RequestBody ProductNameRequest request
    ) {
        // El nuevo nombre aplica al catalogo de la franquicia.
        return useCase.updateProductName(franchiseId, productId, request.name())
                .map(ProductResponse::from);
    }
}
