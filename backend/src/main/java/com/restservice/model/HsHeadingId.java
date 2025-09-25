package com.restservice.model;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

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
