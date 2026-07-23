
package com.mcstorking.repository;

import com.mcstorking.entity.StockList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockListRepository extends JpaRepository<StockList, Long> {
    List<StockList> findAllByOrderByCreatedAtDesc();
}
