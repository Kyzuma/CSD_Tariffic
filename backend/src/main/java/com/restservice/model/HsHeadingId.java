package com.restservice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class HsHeadingId implements Serializable {
    private String hsCatCode;
    private String hsHeadCode;

    public HsHeadingId(String hsCatCode, String hsHeadCode) {
        this.hsCatCode = hsCatCode;
        this.hsHeadCode = hsHeadCode;
    }
}