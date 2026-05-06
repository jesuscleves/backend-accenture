package com.franchise.infrastructure.rest;

import com.franchise.application.inventory.BranchInventoryUseCase;
import com.franchise.infrastructure.rest.dto.inventory.InventoryDtos.AddProductToBranchRequest;
import com.franchise.infrastructure.rest.dto.inventory.InventoryDtos.BranchProductStockResponse;
import com.franchise.infrastructure.rest.dto.inventory.InventoryDtos.StockRequest;
import com.franchise.infrastructure.rest.dto.inventory.InventoryDtos.TopStockProductResponse;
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
@RequestMapping("/api/franchises/{franchiseId}")
public class BranchInventoryController {

    // Caso de uso dedicado al documento de inventario.
    private final BranchInventoryUseCase useCase;

    // Spring entrega el caso de uso al crear el controlador.
    public BranchInventoryController(BranchInventoryUseCase useCase) {
        this.useCase = useCase;
    }

    // Asigna un producto maestro a una sucursal con stock.
    @PostMapping("/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BranchProductStockResponse> addProductToBranch(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody AddProductToBranchRequest request
    ) {
        // El cuerpo trae productId y stock, no el nombre del producto.
        return useCase.addProductToBranch(franchiseId, branchId, request.productId(), request.stock())
                .map(BranchProductStockResponse::from);
    }

    // Lista productos disponibles en una sucursal.
    @GetMapping("/branches/{branchId}/products")
    public Flux<BranchProductStockResponse> findProductsByBranch(
            @PathVariable String franchiseId,
            @PathVariable String branchId
    ) {
        // Une producto maestro con stock de sucursal.
        return useCase.findProductsByBranch(franchiseId, branchId)
                .map(BranchProductStockResponse::from);
    }

    // Cambia el stock de un producto en una sucursal.
    @PatchMapping("/branches/{branchId}/products/{productId}/stock")
    public Mono<BranchProductStockResponse> updateProductStock(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody StockRequest request
    ) {
        // El cambio afecta solo esta sucursal.
        return useCase.updateProductStock(franchiseId, branchId, productId, request.stock())
                .map(BranchProductStockResponse::from);
    }

    // Elimina la disponibilidad de un producto en una sucursal.
    @DeleteMapping("/branches/{branchId}/products/{productId}")
    public Mono<Void> deleteProductFromBranch(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId
    ) {
        // No borra el producto maestro de la franquicia.
        return useCase.deleteProductFromBranch(franchiseId, branchId, productId);
    }

    // Lista el producto con mas stock de cada sucursal.
    @GetMapping("/top-stock-products")
    public Flux<TopStockProductResponse> findTopStockProductsByBranch(@PathVariable String franchiseId) {
        // Calcula el mayor stock por sucursal con base en inventario.
        return useCase.findTopStockProductsByBranch(franchiseId)
                .map(TopStockProductResponse::from);
    }
}
