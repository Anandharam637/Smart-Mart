package com.smartsupermarket.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class BillRequest {

    @NotEmpty(message = "At least one product item is required to generate a bill")
    @Valid
    private List<BillItemRequest> items;

    public BillRequest() {}

    public BillRequest(List<BillItemRequest> items) {
        this.items = items;
    }

    public List<BillItemRequest> getItems() {
        return items;
    }

    public void setItems(List<BillItemRequest> items) {
        this.items = items;
    }

    public static class BillItemRequest {
        private Long productId;
        private String barcode;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity = 1;

        public BillItemRequest() {}

        public BillItemRequest(Long productId, String barcode, Integer quantity) {
            this.productId = productId;
            this.barcode = barcode;
            this.quantity = quantity;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getBarcode() {
            return barcode;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
