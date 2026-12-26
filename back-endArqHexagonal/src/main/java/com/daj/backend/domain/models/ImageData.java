package com.daj.backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.InputStream;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImageData {
    private String name;
    private String contentTipe;
    private InputStream content;
}