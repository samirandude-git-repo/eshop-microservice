package com.eshop.buildingblocks.pagination;

public record PaginationRequest(int pageIndex, int pageSize) {
    public PaginationRequest() {
        this(0, 10);
    }
}
