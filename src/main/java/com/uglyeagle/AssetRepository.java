package com.uglyeagle;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findAllByOrderBySerialNumberAsc();
    List<Asset> findBySerialNumberContainingIgnoreCaseOrderBySerialNumberAsc(String serialNumber);
    Optional<Asset> findBySerialNumberIgnoreCase(String serialNumber);
}