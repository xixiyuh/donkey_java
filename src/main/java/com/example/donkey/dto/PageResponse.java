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
}
