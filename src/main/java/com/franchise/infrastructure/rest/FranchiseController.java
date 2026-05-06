package com.franchise.infrastructure.rest;

import com.franchise.application.FranchiseUseCase;
import com.franchise.infrastructure.rest.dto.BranchResponse;
import com.franchise.infrastructure.rest.dto.FranchiseResponse;
import com.franchise.infrastructure.rest.dto.NameRequest;
import com.franchise.infrastructure.rest.dto.ProductResponse;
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

    // Caso de uso que contiene las reglas de la aplicacion.
    private final FranchiseUseCase useCase;

    // Spring entrega el caso de uso cuando crea el controlador.
    public FranchiseController(FranchiseUseCase useCase) {
        this.useCase = useCase;
    }

    // Crea una franquicia nueva con el nombre recibido.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> createFranchise(@Valid @RequestBody NameRequest request) {
        // Se llama el caso de uso y se prepara la respuesta final.
        return useCase.createFranchise(request.name())
                .map(FranchiseResponse::from);
    }

    // Lista todas las franquicias guardadas.
    @GetMapping
    public Flux<FranchiseResponse> findAllFranchises() {
        // La respuesta sale como una lista reactiva.
        return useCase.findAllFranchises()
                .map(FranchiseResponse::from);
    }

    // Consulta una franquicia completa por id.
    @GetMapping("/{franchiseId}")
    public Mono<FranchiseResponse> findFranchiseById(@PathVariable String franchiseId) {
        // Incluye sus sucursales y productos.
        return useCase.findFranchiseById(franchiseId)
                .map(FranchiseResponse::from);
    }

    // Lista las sucursales de una franquicia.
    @GetMapping("/{franchiseId}/branches")
    public Flux<BranchResponse> findBranchesByFranchise(@PathVariable String franchiseId) {
        // Solo se retornan las sucursales de la franquicia indicada.
        return useCase.findBranchesByFranchise(franchiseId)
                .map(BranchResponse::from);
    }

    // Agrega una sucursal a una franquicia ya guardada.
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody NameRequest request
    ) {
        // El id viene en la ruta y el nombre viene en el cuerpo JSON.
        return useCase.addBranch(franchiseId, request.name())
                .map(FranchiseResponse::from);
    }

    // Lista los productos de una sucursal.
    @GetMapping("/{franchiseId}/branches/{branchId}/products")
    public Flux<ProductResponse> findProductsByBranch(
            @PathVariable String franchiseId,
            @PathVariable String branchId
    ) {
        // Solo se retornan los productos de la sucursal indicada.
        return useCase.findProductsByBranch(franchiseId, branchId)
                .map(ProductResponse::from);
    }

    // Agrega un producto dentro de una sucursal.
    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody ProductRequest request
    ) {
        // El producto necesita nombre y stock inicial.
        return useCase.addProduct(franchiseId, branchId, request.name(), request.stock())
                .map(FranchiseResponse::from);
    }

    // Elimina un producto de una sucursal.
    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<FranchiseResponse> deleteProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId
    ) {
        // Se retorna la franquicia con el producto ya quitado.
        return useCase.deleteProduct(franchiseId, branchId, productId)
                .map(FranchiseResponse::from);
    }

    // Cambia el stock de un producto.
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<FranchiseResponse> updateProductStock(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody StockRequest request
    ) {
        // Solo se modifica la cantidad de stock.
        return useCase.updateProductStock(franchiseId, branchId, productId, request.stock())
                .map(FranchiseResponse::from);
    }

    // Lista el producto con mas stock de cada sucursal.
    @GetMapping("/{franchiseId}/top-stock-products")
    public Flux<TopStockProductResponse> findTopStockProductsByBranch(@PathVariable String franchiseId) {
        // La respuesta sale como lista reactiva.
        return useCase.findTopStockProductsByBranch(franchiseId)
                .map(TopStockProductResponse::from);
    }

    // Cambia el nombre de una franquicia.
    @PatchMapping("/{franchiseId}/name")
    public Mono<FranchiseResponse> updateFranchiseName(
            @PathVariable String franchiseId,
            @Valid @RequestBody NameRequest request
    ) {
        // Se conserva el resto de datos de la franquicia.
        return useCase.updateFranchiseName(franchiseId, request.name())
                .map(FranchiseResponse::from);
    }

    // Cambia el nombre de una sucursal.
    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<FranchiseResponse> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody NameRequest request
    ) {
        // Se busca la sucursal dentro de la franquicia indicada.
        return useCase.updateBranchName(franchiseId, branchId, request.name())
                .map(FranchiseResponse::from);
    }

    // Cambia el nombre de un producto.
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<FranchiseResponse> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody NameRequest request
    ) {
        // Se busca el producto dentro de la sucursal indicada.
        return useCase.updateProductName(franchiseId, branchId, productId, request.name())
                .map(FranchiseResponse::from);
    }
}
