package com.restservice.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "hs_code_flat", schema = "public")
@Immutable
public class HsCodeFlat implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "full_code", nullable = false, length = 20)
    private String fullCode;

    @Column(name = "hs_code", length = 20)
    private String hsCode;
    @Column(name = "hs_sub_code", length = 20)
    private String hsSubCode;
    @Column(name = "item_desc")
    private String itemDesc;
    @Column(name = "chapter_code", length = 10)
    private String chapterCode;
    @Column(name = "chapter_desc")
    private String chapterDesc;
    @Column(name = "heading_code", length = 10)
    private String headingCode;
    @Column(name = "heading_desc")
    private String headingDesc;
    @Column(name = "chapter_heading_code", length = 20)
    private String chapterHeadingCode;
    @Column(name = "display_code", length = 20)
    private String displayCode;

    protected HsCodeFlat() {
    }

    public String getFullCode() {
        return fullCode;
    }
    public String getHsCode() {
        return hsCode;
    }
    public String getHsSubCode() {
        return hsSubCode;
    }
    public String getItemDesc() {
        return itemDesc;
    }
    public String getChapterCode() {
        return chapterCode;
    }
    public String getChapterDesc() {
        return chapterDesc;
    }
    public String getHeadingCode() {
        return headingCode;
    }
    public String getHeadingDesc() {
        return headingDesc;
    }
    public String getChapterHeadingCode() {
        return chapterHeadingCode;
    }
    public String getDisplayCode() {
        return displayCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof HsCodeFlat))
            return false;
        HsCodeFlat that = (HsCodeFlat) o;
        return Objects.equals(fullCode, that.fullCode);
    }
    @Override
    public int hashCode() {
        return Objects.hash(fullCode);
    }
}
