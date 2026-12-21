package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import com.ccsw.tutorial.loan.model.LoanDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.ccsw.tutorial.loan.model.LoanSearchDto;
import org.springframework.data.jpa.domain.Specification;
import com.ccsw.tutorial.customer.CustomerService;
import com.ccsw.tutorial.game.GameService;
import com.ccsw.tutorial.customer.model.Customer;
import com.ccsw.tutorial.game.model.Game;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    @Autowired
    CustomerService customerService;

    @Autowired
    GameService gameService;

    @Autowired
    LoanRepository loanRepository;

    @Override
    public Page<Loan> findPage(LoanSearchDto dto) {

        Specification<Loan> spec = LoanSpecification.hasGame(dto.getGameId())
                .and(LoanSpecification.hasCustomer(dto.getCustomerId()))
                .and(LoanSpecification.activeOnDate(dto.getDate()));

        return loanRepository.findAll(spec, dto.getPageable().getPageable());
    }

    @Override
    public void save(Long id, LoanDto dto) {

        Loan loan;

        if (id == null) {
            loan = new Loan();
        } else {
            loan = loanRepository.findById(id).orElse(null);

            if (loan == null) {
                throw new RuntimeException("Loan not found");
            }
        }

        Customer customer = customerService.get(dto.getCustomer().getId());
        Game game = gameService.get(dto.getGame().getId());

        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        if (game == null) {
            throw new RuntimeException("Game not found");
        }

        loan.setCustomer(customer);
        loan.setGame(game);

        if (dto.getStartDate() == null || dto.getEndDate() == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias");
        }

        long days = ChronoUnit.DAYS.between(
                dto.getStartDate(),
                dto.getEndDate()
        );

        if (days > 13) {
            throw new IllegalArgumentException(
                    "El préstamo no puede superar los 14 días"
            );
        }


        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio"
            );
        }

        boolean gameAlreadyLoaned;

        if (id == null) {

            gameAlreadyLoaned =
                    loanRepository.existsByGameIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                            dto.getGame().getId(),
                            dto.getEndDate(),
                            dto.getStartDate()
                    );

        } else {

            gameAlreadyLoaned =
                    loanRepository.existsByGameIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                            dto.getGame().getId(),
                            id,
                            dto.getEndDate(),
                            dto.getStartDate()
                    );
        }

        if (gameAlreadyLoaned) {
            throw new IllegalArgumentException(
                    "El juego ya está prestado durante ese periodo"
            );
        }

        List<Loan> customerLoans =
                loanRepository.findByCustomerIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        dto.getCustomer().getId(),
                        dto.getEndDate(),
                        dto.getStartDate()
                );

        customerLoans.removeIf(existingLoan -> existingLoan.getId().equals(id));

        for (LocalDate day = dto.getStartDate();
             !day.isAfter(dto.getEndDate());
             day = day.plusDays(1)) {

            LocalDate currentDay = day;

            long activeLoans = customerLoans.stream()
                    .filter(existingLoan ->
                            !existingLoan.getStartDate().isAfter(currentDay)
                                    && !existingLoan.getEndDate().isBefore(currentDay))
                    .count();

            if (activeLoans >= 2) {
                throw new IllegalArgumentException(
                        "El cliente no puede tener más de 2 juegos prestados el mismo día"
                );
            }
        }


        loan.setStartDate(dto.getStartDate());
        loan.setEndDate(dto.getEndDate());

        loanRepository.save(loan);
    }

    @Override
    public void delete(Long id) throws Exception {

        Loan loan = loanRepository.findById(id).orElse(null);

        if (loan == null) {
            throw new Exception("Loan not found");
        }

        loanRepository.deleteById(id);
    }
}