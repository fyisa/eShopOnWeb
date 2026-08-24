package com.eshop.mall.dto;

import java.util.List;

public record PageResponse<T>(List<T> list, int page, int size, long total, int pages) {
}
