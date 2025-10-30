package com.restservice.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class HsHeadingId implements Serializable {
    private String hsCatCode;
    private String hsHeadCode;

    // Default constructor (required by JPA)
    public HsHeadingId() {
    }

    public HsHeadingId(String hsCatCode, String hsHeadCode) {
        this.hsCatCode = hsCatCode;
        this.hsHeadCode = hsHeadCode;
    }

    // equals and hashCode (important for composite keys)
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        HsHeadingId that = (HsHeadingId) o;
        return Objects.equals(hsCatCode, that.hsCatCode) && Objects.equals(hsHeadCode, that.hsHeadCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hsCatCode, hsHeadCode);
    }

    @Override
    public String toString() {
        return "HsHeadingId{" + "hsCatCode='" + hsCatCode + '\'' + ", hsHeadCode='" + hsHeadCode + '\'' + '}';
    }
}
