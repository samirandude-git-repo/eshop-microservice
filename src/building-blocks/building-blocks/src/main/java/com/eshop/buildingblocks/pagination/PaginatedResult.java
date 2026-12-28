package com.eshop.buildingblocks.pagination;

import java.util.List;

public record PaginatedResult<T>(int pageIndex, int pageSize, long count, List<T> data) {
}
