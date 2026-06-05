package org.example.repository;

import org.example.entity.Transaction;
import org.example.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    boolean existsByAccountId(Long accountId);

    List<Transaction> findByAccountId(Long accountId);

    @Query("SELECT COALESCE(SUM(t.amount), 0.0) FROM Transaction t WHERE t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.type = org.example.entity.TransactionType.EXPENSE GROUP BY t.category")
    List<Object[]> sumExpensesGroupedByCategory();

    @Query("SELECT t FROM Transaction t WHERE " +
           "(:from IS NULL OR t.date >= :from) AND " +
           "(:to IS NULL OR t.date <= :to) AND " +
           "(:type IS NULL OR t.type = :type)")
    List<Transaction> findByFilters(@Param("from") LocalDate from,
                                    @Param("to") LocalDate to,
                                    @Param("type") TransactionType type);
}
