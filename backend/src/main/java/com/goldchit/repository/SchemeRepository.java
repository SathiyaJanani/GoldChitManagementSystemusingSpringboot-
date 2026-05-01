package com.goldchit.repository;

import com.goldchit.model.Scheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SchemeRepository extends JpaRepository<Scheme, String> {
    List<Scheme> findByStatus(String status);
    List<Scheme> findBySchemeType(String schemeType);
}
