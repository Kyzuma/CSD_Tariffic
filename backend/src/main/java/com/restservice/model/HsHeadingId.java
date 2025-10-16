package com.restservice.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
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

    // Getters and setters
    public String getHsCatCode() {
        return hsCatCode;
    }

    public void setHsCatCode(String hsCatCode) {
        this.hsCatCode = hsCatCode;
    }

    public String getHsHeadCode() {
        return hsHeadCode;
    }

    public void setHsHeadCode(String hsHeadCode) {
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
