package com.restservice.repository;

import java.util.List;

import com.restservice.model.HsCodeFlat;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HsCodeFlatRepository extends JpaRepository<HsCodeFlat, String> {

    // first window
    @Query(value = """
            SELECT * FROM public.hs_code_flat
            ORDER BY full_code ASC
            """, nativeQuery = true)
    List<HsCodeFlat> firstWindow(Pageable pageable);

    // next windows by keyset
    @Query(value = """
            SELECT * FROM public.hs_code_flat
            WHERE full_code > :after
            ORDER BY full_code ASC
            """, nativeQuery = true)
    List<HsCodeFlat> nextWindow(@Param("after") String after, Pageable pageable);
}
