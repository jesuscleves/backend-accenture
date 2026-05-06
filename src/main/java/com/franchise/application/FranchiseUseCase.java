package com.franchise.application;

import com.franchise.domain.exception.BadRequestException;
import com.franchise.domain.exception.NotFoundException;
import com.franchise.domain.model.Branch;
import com.franchise.domain.model.Franchise;
import com.franchise.domain.model.Product;
import com.franchise.domain.model.TopStockProduct;
import com.franchise.domain.port.FranchiseRepositoryPort;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class FranchiseUseCase {

    private final FranchiseRepositoryPort repository;

    public FranchiseUseCase(FranchiseRepositoryPort repository) {
        this.repository = repository;
    }

    // Esta clase tiene las reglas principales antes de guardar datos.
    public Mono<Franchise> createFranchise(String name) {
        return Mono.defer(() -> repository.save(new Franchise(newId(), cleanName(name), List.of())));
    }

    // Lista todas las franquicias guardadas.
    public Flux<Franchise> findAllFranchises() {
        return repository.findAll();
    }

    // Consulta una franquicia por id.
    public Mono<Franchise> findFranchiseById(String franchiseId) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            return findFranchise(cleanFranchiseId);
        });
    }

    // Lista las sucursales de una franquicia.
    public Flux<Branch> findBranchesByFranchise(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            return findFranchise(cleanFranchiseId)
                    .flatMapMany(franchise -> Flux.fromIterable(franchise.branches()));
        });
    }

    // Lista los productos de una sucursal.
    public Flux<Product> findProductsByBranch(String franchiseId, String branchId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");

            return findFranchise(cleanFranchiseId)
                    .flatMapMany(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        return Flux.fromIterable(branch.products());
                    });
        });
    }

    // Agrega una sucursal a una franquicia existente.
    public Mono<Franchise> addBranch(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        ensureBranchNameIsFree(franchise.branches(), cleanBranchName, null);

                        List<Branch> branches = new ArrayList<>(franchise.branches());
                        branches.add(new Branch(newId(), cleanBranchName, List.of()));

                        return repository.save(new Franchise(franchise.id(), franchise.name(), branches));
                    });
        });
    }

    // Agrega un producto dentro de una sucursal.
    public Mono<Franchise> addProduct(String franchiseId, String branchId, String name, Integer stock) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductName = cleanName(name);
            int cleanStock = cleanStock(stock);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        ensureProductNameIsFree(branch.products(), cleanProductName, null);

                        List<Product> products = new ArrayList<>(branch.products());
                        products.add(new Product(newId(), cleanProductName, cleanStock));

                        Branch updatedBranch = new Branch(branch.id(), branch.name(), products);
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    // Elimina un producto de una sucursal.
    public Mono<Franchise> deleteProduct(String franchiseId, String branchId, String productId) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        List<Product> products = branch.products().stream()
                                .filter(product -> !product.id().equals(cleanProductId))
                                .toList();

                        if (products.size() == branch.products().size()) {
                            throw new NotFoundException("Producto no encontrado");
                        }

                        Branch updatedBranch = new Branch(branch.id(), branch.name(), products);
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    // Cambia solo el stock de un producto.
    public Mono<Franchise> updateProductStock(String franchiseId, String branchId, String productId, Integer stock) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");
            int cleanStock = cleanStock(stock);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        findProduct(branch.products(), cleanProductId);

                        List<Product> products = branch.products().stream()
                                .map(product -> product.id().equals(cleanProductId)
                                        ? new Product(product.id(), product.name(), cleanStock)
                                        : product)
                                .toList();

                        Branch updatedBranch = new Branch(branch.id(), branch.name(), products);
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    // Retorna el producto con mas stock por cada sucursal.
    public Flux<TopStockProduct> findTopStockProductsByBranch(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");

            return findFranchise(cleanFranchiseId)
                    .flatMapMany(franchise -> Flux.fromIterable(franchise.branches())
                            .flatMap(branch -> Mono.justOrEmpty(branch.products().stream()
                                    .max(Comparator.comparingInt(Product::stock))
                                    .map(product -> new TopStockProduct(
                                            branch.id(),
                                            branch.name(),
                                            product.id(),
                                            product.name(),
                                            product.stock()
                                    )))));
        });
    }

    // Cambia el nombre de la franquicia.
    public Mono<Franchise> updateFranchiseName(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> repository.save(new Franchise(franchise.id(), cleanName, franchise.branches())));
        });
    }

    // Cambia el nombre de una sucursal.
    public Mono<Franchise> updateBranchName(String franchiseId, String branchId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        ensureBranchNameIsFree(franchise.branches(), cleanName, branch.id());

                        Branch updatedBranch = new Branch(branch.id(), cleanName, branch.products());
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    // Cambia el nombre de un producto.
    public Mono<Franchise> updateProductName(String franchiseId, String branchId, String productId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "El id de la franquicia es obligatorio");
            String cleanBranchId = cleanId(branchId, "El id de la sucursal es obligatorio");
            String cleanProductId = cleanId(productId, "El id del producto es obligatorio");
            String cleanName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        findProduct(branch.products(), cleanProductId);
                        ensureProductNameIsFree(branch.products(), cleanName, cleanProductId);

                        List<Product> products = branch.products().stream()
                                .map(product -> product.id().equals(cleanProductId)
                                        ? new Product(product.id(), cleanName, product.stock())
                                        : product)
                                .toList();

                        Branch updatedBranch = new Branch(branch.id(), branch.name(), products);
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    // Busca la franquicia y falla si no existe.
    private Mono<Franchise> findFranchise(String franchiseId) {
        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franquicia no encontrada")));
    }

    // Reemplaza una sucursal dentro de la franquicia y guarda el cambio.
    private Mono<Franchise> saveWithUpdatedBranch(Franchise franchise, Branch updatedBranch) {
        List<Branch> branches = franchise.branches().stream()
                .map(branch -> branch.id().equals(updatedBranch.id()) ? updatedBranch : branch)
                .toList();

        return repository.save(new Franchise(franchise.id(), franchise.name(), branches));
    }

    // Busca una sucursal dentro de una franquicia.
    private Branch findBranch(List<Branch> branches, String branchId) {
        return branches.stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Sucursal no encontrada"));
    }

    // Busca un producto dentro de una sucursal.
    private Product findProduct(List<Product> products, String productId) {
        return products.stream()
                .filter(product -> product.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));
    }

    // Evita nombres repetidos de sucursal en la misma franquicia.
    private void ensureBranchNameIsFree(List<Branch> branches, String name, String currentBranchId) {
        boolean nameExists = branches.stream()
                .anyMatch(branch -> !branch.id().equals(currentBranchId) && branch.name().equalsIgnoreCase(name));

        if (nameExists) {
            throw new BadRequestException("El nombre de la sucursal ya existe en esta franquicia");
        }
    }

    // Evita nombres repetidos de producto en la misma sucursal.
    private void ensureProductNameIsFree(List<Product> products, String name, String currentProductId) {
        boolean nameExists = products.stream()
                .anyMatch(product -> !product.id().equals(currentProductId) && product.name().equalsIgnoreCase(name));

        if (nameExists) {
            throw new BadRequestException("El nombre del producto ya existe en esta sucursal");
        }
    }

    // Limpia el nombre y valida que no venga vacio.
    private String cleanName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("El nombre es obligatorio");
        }

        return name.trim();
    }

    // Limpia el id y valida que no venga vacio.
    private String cleanId(String id, String message) {
        if (id == null || id.trim().isEmpty()) {
            throw new BadRequestException(message);
        }

        return id.trim();
    }

    // Valida que el stock exista y no sea negativo.
    private int cleanStock(Integer stock) {
        if (stock == null) {
            throw new BadRequestException("El stock es obligatorio");
        }
        if (stock < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }

        return stock;
    }

    // Genera ids simples para elementos nuevos.
    private String newId() {
        return UUID.randomUUID().toString();
    }
}
