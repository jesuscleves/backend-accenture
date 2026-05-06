package com.franchise.infrastructure.rest.dto.inventory;

import com.franchise.domain.model.BranchProductStock;
import com.franchise.domain.model.TopStockProduct;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class InventoryDtos {

    private InventoryDtos() {
        // Constructor privado para agrupar DTOs sin crear objetos.
    }

    public record AddProductToBranchRequest(
            @NotBlank(message = "El id del producto es obligatorio")
            String productId,

            @NotNull(message = "El stock es obligatorio")
            @Min(value = 0, message = "El stock no puede ser negativo")
            Integer stock
    ) {
        // Datos para asignar un producto maestro a una sucursal.
    }

    public record StockRequest(
            @NotNull(message = "El stock es obligatorio")
            @Min(value = 0, message = "El stock no puede ser negativo")
            Integer stock
    ) {
        // Datos usados para cambiar stock local.
    }

    public record BranchProductStockResponse(
            String branchId,
            String branchName,
            String productId,
            String productName,
            int stock
    ) {

        // Convierte la disponibilidad de sucursal en respuesta HTTP.
        public static BranchProductStockResponse from(BranchProductStock product) {
            return new BranchProductStockResponse(
                    product.branchId(),
                    product.branchName(),
                    product.productId(),
                    product.productName(),
                    product.stock()
            );
        }
    }

    public record TopStockProductResponse(
            String branchId,
            String branchName,
            String productId,
            String productName,
            int stock
    ) {

        // Convierte el mayor stock por sucursal en respuesta HTTP.
        public static TopStockProductResponse from(TopStockProduct product) {
            return new TopStockProductResponse(
                    product.branchId(),
                    product.branchName(),
                    product.productId(),
                    product.productName(),
                    product.stock()
            );
        }
    }
}
