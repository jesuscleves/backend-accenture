package com.franchise.infrastructure.rest;

import com.franchise.application.FranchiseUseCase;
import com.franchise.infrastructure.rest.dto.FranchiseResponse;
import com.franchise.infrastructure.rest.dto.NameRequest;
import com.franchise.infrastructure.rest.dto.ProductRequest;
import com.franchise.infrastructure.rest.dto.StockRequest;
import com.franchise.infrastructure.rest.dto.TopStockProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/franchises")
public class FranchiseController {

    private final FranchiseUseCase useCase;

    public FranchiseController(FranchiseUseCase useCase) {
        this.useCase = useCase;
    }

    // Las rutas reciben la solicitud y entregan la respuesta en JSON.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> createFranchise(@Valid @RequestBody NameRequest request) {
        return useCase.createFranchise(request.name())
                .map(FranchiseResponse::from);
    }

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody NameRequest request
    ) {
        return useCase.addBranch(franchiseId, request.name())
                .map(FranchiseResponse::from);
    }

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody ProductRequest request
    ) {
        return useCase.addProduct(franchiseId, branchId, request.name(), request.stock())
                .map(FranchiseResponse::from);
    }

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<FranchiseResponse> deleteProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId
    ) {
        return useCase.deleteProduct(franchiseId, branchId, productId)
                .map(FranchiseResponse::from);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<FranchiseResponse> updateProductStock(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody StockRequest request
    ) {
        return useCase.updateProductStock(franchiseId, branchId, productId, request.stock())
                .map(FranchiseResponse::from);
    }

    @GetMapping("/{franchiseId}/top-stock-products")
    public Flux<TopStockProductResponse> findTopStockProductsByBranch(@PathVariable String franchiseId) {
        return useCase.findTopStockProductsByBranch(franchiseId)
                .map(TopStockProductResponse::from);
    }

    @PatchMapping("/{franchiseId}/name")
    public Mono<FranchiseResponse> updateFranchiseName(
            @PathVariable String franchiseId,
            @Valid @RequestBody NameRequest request
    ) {
        return useCase.updateFranchiseName(franchiseId, request.name())
                .map(FranchiseResponse::from);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<FranchiseResponse> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody NameRequest request
    ) {
        return useCase.updateBranchName(franchiseId, branchId, request.name())
                .map(FranchiseResponse::from);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<FranchiseResponse> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody NameRequest request
    ) {
        return useCase.updateProductName(franchiseId, branchId, productId, request.name())
                .map(FranchiseResponse::from);
    }
}
