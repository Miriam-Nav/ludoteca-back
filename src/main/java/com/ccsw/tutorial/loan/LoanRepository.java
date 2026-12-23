package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {

    /**
     * Comprueba si existe algún préstamo de ese juego que se solape con el rango de fechas.
     *
     * @param gameId PK del juego
     * @param endDate fecha de fin del rango a comprobar
     * @param startDate fecha de inicio del rango a comprobar
     * @return {@code true} si el juego ya está prestado en algún día del rango
     */
    boolean existsByGameIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long gameId,
            LocalDate endDate,
            LocalDate startDate
    );

    /**
     * Comprueba si existe algún préstamo de ese juego que se solape con el rango de fechas,
     * excluyendo el préstamo indicado por {@code loanId} (para validaciones al editar).
     *
     * @param gameId PK del juego
     * @param loanId PK del préstamo a excluir
     * @param endDate fecha de fin del rango a comprobar
     * @param startDate fecha de inicio del rango a comprobar
     * @return {@code true} si existe otro préstamo solapado para ese juego
     */
    boolean existsByGameIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long gameId,
            Long loanId,
            LocalDate endDate,
            LocalDate startDate
    );

    /**
     * Recupera todos los préstamos de un cliente que se solapen con el rango de fechas.
     *
     * @param customerId PK del cliente
     * @param endDate fecha de fin del rango
     * @param startDate fecha de inicio del rango
     * @return {@link List} de {@link Loan} solapados del cliente
     */
    List<Loan> findByCustomerIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long customerId,
            LocalDate endDate,
            LocalDate startDate
    );

}