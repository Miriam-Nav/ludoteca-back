package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import com.ccsw.tutorial.loan.model.LoanDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

        // Junta los filtros de juego, cliente y fecha en una sola Specification
        Specification<Loan> spec = LoanSpecification.hasGame(dto.getGameId())
                .and(LoanSpecification.hasCustomer(dto.getCustomerId()))
                .and(LoanSpecification.activeOnDate(dto.getDate()));

        // Busca los préstamos filtrados y paginados
        return loanRepository.findAll(spec, dto.getPageable().getPageable());
    }

    @Override
    public void save(Long id, LoanDto dto) {

        Loan loan;

        // Si no hay id es préstamo nuevo, si hay id es una modificación
        if (id == null) {
            loan = new Loan();
        } else {
            // Saca el préstamo de la base de datos
            loan = loanRepository.findById(id).orElse(null);

            // Si no existe lanza RuntimeException (devuelve HTTP 500)
            if (loan == null) {
                throw new RuntimeException("Loan not found");
            }
        }

        // Comprueba que vienen el cliente y el juego seleccionados
        if (dto == null || dto.getCustomer() == null || dto.getCustomer().getId() == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }

        if (dto.getGame() == null || dto.getGame().getId() == null) {
            throw new IllegalArgumentException("El juego es obligatorio");
        }

        // Busca el cliente y el juego en la base de datos
        Customer customer = customerService.get(dto.getCustomer().getId());
        Game game = gameService.get(dto.getGame().getId());

        // Si el cliente no existe lanza error
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        // Si el juego no existe lanza error
        if (game == null) {
            throw new RuntimeException("Game not found");
        }

        // Comprueba que se han introducido las dos fechas
        if (dto.getStartDate() == null || dto.getEndDate() == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias");
        }

        // Comprueba que la fecha de fin no sea anterior a la de inicio
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }

        // Calcula los días entre la fecha de inicio y la fecha de fin
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate());

        // Si supera 14 días contando inicio y fin lanza error de validación
        if (days > 13) {
            throw new IllegalArgumentException("El préstamo no puede superar los 14 días");
        }

        // Comprueba si el juego ya está prestado en alguna fecha de ese rango
        boolean gameAlreadyLoaned;

        if (id == null) {
            gameAlreadyLoaned = loanRepository.existsByGameIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    dto.getGame().getId(),
                    dto.getEndDate(),
                    dto.getStartDate());

        } else {

            // Si es modificación excluye el propio préstamo para no chocar consigo mismo
            gameAlreadyLoaned = loanRepository
                    .existsByGameIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                            dto.getGame().getId(),
                            id,
                            dto.getEndDate(),
                            dto.getStartDate());
        }

        // Si ya está prestado en esas fechas lanza error de validación
        if (gameAlreadyLoaned) {
            throw new IllegalArgumentException("El juego ya está prestado durante ese periodo");
        }

        // Saca todos los préstamos del cliente que se solapan con esas fechas
        List<Loan> customerLoans = loanRepository.findByCustomerIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                dto.getCustomer().getId(),
                dto.getEndDate(),
                dto.getStartDate());

        // Si es modificación quita de la lista el propio préstamo que se está editando
        customerLoans.removeIf(existingLoan -> existingLoan.getId().equals(id));

        // Recorre día a día el rango para comprobar que el cliente no tiene ya 2 juegos prestados ese día
        for (LocalDate day = dto.getStartDate(); !day.isAfter(dto.getEndDate()); day = day.plusDays(1)) {

            LocalDate currentDay = day;

            long activeLoans = customerLoans.stream()
                    .filter(existingLoan -> !existingLoan.getStartDate().isAfter(currentDay)
                            && !existingLoan.getEndDate().isBefore(currentDay))
                    .count();

            if (activeLoans >= 2) {
                throw new IllegalArgumentException("El cliente no puede tener más de 2 juegos prestados el mismo día");
            }
        }

        // Asigna cliente, juego y fechas al préstamo ya validado y lo guarda en la base de datos
        loan.setCustomer(customer);
        loan.setGame(game);
        loan.setStartDate(dto.getStartDate());
        loan.setEndDate(dto.getEndDate());

        loanRepository.save(loan);
    }

    @Override
    public void delete(Long id) throws Exception {

        // Saca el préstamo de la base de datos, si no existe lanza error
        Loan loan = loanRepository.findById(id).orElse(null);

        if (loan == null) {
            throw new Exception("Loan not found");
        }

        // Elimina el préstamo de la base de datos por su id
        loanRepository.deleteById(id);
    }
}