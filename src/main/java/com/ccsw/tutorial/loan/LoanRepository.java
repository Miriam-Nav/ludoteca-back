package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDate;
import java.util.List;


public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {
    boolean existsByGameIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long gameId,
            LocalDate endDate,
            LocalDate startDate
    );

    boolean existsByGameIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long gameId,
            Long loanId,
            LocalDate endDate,
            LocalDate startDate
    );

    List<Loan> findByCustomerIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long customerId,
            LocalDate endDate,
            LocalDate startDate
    );


}