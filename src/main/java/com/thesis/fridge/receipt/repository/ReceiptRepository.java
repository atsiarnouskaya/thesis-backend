package com.thesis.fridge.receipt.repository;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.receipt.dto.ReceiptDto;
import com.thesis.fridge.receipt.entity.ReceiptMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReceiptRepository extends JpaRepository<ReceiptMap, UUID> {

    @NativeQuery("""
            SELECT rm.product_name_from_receipt AS productNameFromReceipt, rm.product_provided_by_user AS userProvidedProductName
            FROM receipt_map rm
            WHERE rm.product_name_from_receipt IN (:productList) AND user_id = (:user_id)
            """)
    List<ReceiptDto.ReceiptResponseRow> getAllByNameIn(@Param("productList") List<String> productList, @Param("user_id") UUID user_id);

    List<ReceiptMap> getAllByUser(User user);
}
