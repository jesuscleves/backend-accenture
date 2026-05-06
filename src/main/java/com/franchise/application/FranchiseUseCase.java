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

    // This class keeps the main rules before data is saved.
    public Mono<Franchise> createFranchise(String name) {
        return Mono.defer(() -> repository.save(new Franchise(newId(), cleanName(name), List.of())));
    }

    public Mono<Franchise> addBranch(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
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

    public Mono<Franchise> addProduct(String franchiseId, String branchId, String name, Integer stock) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanBranchId = cleanId(branchId, "Branch id is required");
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

    public Mono<Franchise> deleteProduct(String franchiseId, String branchId, String productId) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanBranchId = cleanId(branchId, "Branch id is required");
            String cleanProductId = cleanId(productId, "Product id is required");

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> {
                        Branch branch = findBranch(franchise.branches(), cleanBranchId);
                        List<Product> products = branch.products().stream()
                                .filter(product -> !product.id().equals(cleanProductId))
                                .toList();

                        if (products.size() == branch.products().size()) {
                            throw new NotFoundException("Product not found");
                        }

                        Branch updatedBranch = new Branch(branch.id(), branch.name(), products);
                        return saveWithUpdatedBranch(franchise, updatedBranch);
                    });
        });
    }

    public Mono<Franchise> updateProductStock(String franchiseId, String branchId, String productId, Integer stock) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanBranchId = cleanId(branchId, "Branch id is required");
            String cleanProductId = cleanId(productId, "Product id is required");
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

    public Flux<TopStockProduct> findTopStockProductsByBranch(String franchiseId) {
        return Flux.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");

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

    public Mono<Franchise> updateFranchiseName(String franchiseId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanName = cleanName(name);

            return findFranchise(cleanFranchiseId)
                    .flatMap(franchise -> repository.save(new Franchise(franchise.id(), cleanName, franchise.branches())));
        });
    }

    public Mono<Franchise> updateBranchName(String franchiseId, String branchId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanBranchId = cleanId(branchId, "Branch id is required");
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

    public Mono<Franchise> updateProductName(String franchiseId, String branchId, String productId, String name) {
        return Mono.defer(() -> {
            String cleanFranchiseId = cleanId(franchiseId, "Franchise id is required");
            String cleanBranchId = cleanId(branchId, "Branch id is required");
            String cleanProductId = cleanId(productId, "Product id is required");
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

    private Mono<Franchise> findFranchise(String franchiseId) {
        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franchise not found")));
    }

    private Mono<Franchise> saveWithUpdatedBranch(Franchise franchise, Branch updatedBranch) {
        List<Branch> branches = franchise.branches().stream()
                .map(branch -> branch.id().equals(updatedBranch.id()) ? updatedBranch : branch)
                .toList();

        return repository.save(new Franchise(franchise.id(), franchise.name(), branches));
    }

    private Branch findBranch(List<Branch> branches, String branchId) {
        return branches.stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Branch not found"));
    }

    private Product findProduct(List<Product> products, String productId) {
        return products.stream()
                .filter(product -> product.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    private void ensureBranchNameIsFree(List<Branch> branches, String name, String currentBranchId) {
        boolean nameExists = branches.stream()
                .anyMatch(branch -> !branch.id().equals(currentBranchId) && branch.name().equalsIgnoreCase(name));

        if (nameExists) {
            throw new BadRequestException("Branch name already exists in this franchise");
        }
    }

    private void ensureProductNameIsFree(List<Product> products, String name, String currentProductId) {
        boolean nameExists = products.stream()
                .anyMatch(product -> !product.id().equals(currentProductId) && product.name().equalsIgnoreCase(name));

        if (nameExists) {
            throw new BadRequestException("Product name already exists in this branch");
        }
    }

    private String cleanName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("Name is required");
        }

        return name.trim();
    }

    private String cleanId(String id, String message) {
        if (id == null || id.trim().isEmpty()) {
            throw new BadRequestException(message);
        }

        return id.trim();
    }

    private int cleanStock(Integer stock) {
        if (stock == null) {
            throw new BadRequestException("Stock is required");
        }
        if (stock < 0) {
            throw new BadRequestException("Stock cannot be negative");
        }

        return stock;
    }

    private String newId() {
        return UUID.randomUUID().toString();
    }
}
