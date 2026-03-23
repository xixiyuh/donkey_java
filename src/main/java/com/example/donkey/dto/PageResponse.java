package com.example.donkey.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageResponse<T> {
    private List<T> content;
    private long totalElements;
    private int totalPages;
    private int number;  // 当前页
    private int size;    // 每页大小
    private boolean first;  // 是否为第一页
    private boolean last;   // 是否为最后一页
}
