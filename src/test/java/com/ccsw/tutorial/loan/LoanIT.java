package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.common.pagination.PageableRequest;
import com.ccsw.tutorial.loan.model.LoanDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import com.ccsw.tutorial.loan.model.LoanSearchDto;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

import com.ccsw.tutorial.customer.model.CustomerDto;
import com.ccsw.tutorial.game.model.GameDto;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class LoanIT {

    private static final String LOCALHOST = "http://localhost:";
    private static final String SERVICE_PATH = "/loan";

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void findFirstPageShouldReturnThreeLoans() {

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":3"));
    }

    @Test
    public void findByGameShouldReturnOneLoan() {

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setGameId(1L);
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":1"));
    }

    @Test
    public void findByCustomerShouldReturnOneLoan() {

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setCustomerId(2L);
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":1"));
    }


    @Test
    public void findByDateShouldReturnThreeLoans() {

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setDate(LocalDate.of(2026, 12, 6));
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":3"));
    }

    @Test
    public void findByDateWithoutLoansShouldReturnEmpty() {

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setDate(LocalDate.of(2026, 12, 20));
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":0"));
    }

    @Test
    public void findByGameCustomerAndDateShouldReturnOneLoan() {

        LoanSearchDto searchDto = new LoanSearchDto();

        searchDto.setGameId(1L);
        searchDto.setCustomerId(1L);
        searchDto.setDate(LocalDate.of(2026, 12, 5));
        searchDto.setPageable(new PageableRequest(0, 5));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":1"));
    }

    @Test
    public void saveWithoutIdShouldCreateNewLoan() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game = new GameDto();
        game.setId(2L);

        dto.setCustomer(customer);
        dto.setGame(game);
        dto.setStartDate(LocalDate.of(2026, 12, 17));
        dto.setEndDate(LocalDate.of(2026, 12, 20));

        ResponseEntity<Void> saveResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(HttpStatus.OK, saveResponse.getStatusCode());

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setPageable(new PageableRequest(0, 10));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":4"));
    }

    @Test
    public void modifyExistingLoanShouldUpdateLoan() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(2L);

        GameDto game = new GameDto();
        game.setId(3L);

        dto.setCustomer(customer);
        dto.setGame(game);
        dto.setStartDate(LocalDate.of(2026, 12, 15));
        dto.setEndDate(LocalDate.of(2026, 12, 20));

        ResponseEntity<Void> saveResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/1",
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(HttpStatus.OK, saveResponse.getStatusCode());

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setCustomerId(2L);
        searchDto.setGameId(3L);
        searchDto.setPageable(new PageableRequest(0, 10));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":1"));
    }

    @Test
    public void deleteExistingLoanShouldDeleteLoan() {

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/1",
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());

        LoanSearchDto searchDto = new LoanSearchDto();
        searchDto.setPageable(new PageableRequest(0, 10));

        ResponseEntity<String> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.POST,
                new HttpEntity<>(searchDto),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("\"totalElements\":2"));
    }

    @Test
    public void deleteNotExistingLoanShouldReturnError() {

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/999",
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );
    }

    @Test
    public void saveWithEndDateBeforeStartDateShouldReturnError() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game = new GameDto();
        game.setId(2L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 20));
        dto.setEndDate(LocalDate.of(2026, 12, 15));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );
    }

    @Test
    public void saveLoanLongerThan14DaysShouldReturnError() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game = new GameDto();
        game.setId(2L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 1));
        dto.setEndDate(LocalDate.of(2026, 12, 15));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );
    }

    @Test
    public void saveLoanWithExactly14DaysShouldSucceed() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game = new GameDto();
        game.setId(2L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 17));
        dto.setEndDate(LocalDate.of(2026, 12, 30));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void saveLoanWithOverlappingDatesShouldReturnError() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(2L);

        GameDto game = new GameDto();
        game.setId(1L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 5));
        dto.setEndDate(LocalDate.of(2026, 12, 10));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );
    }

    @Test
    public void saveLoanWithoutOverlappingDatesShouldSucceed() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(2L);

        GameDto game = new GameDto();
        game.setId(1L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 8));
        dto.setEndDate(LocalDate.of(2026, 12, 12));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void modifyLoanWithSameDatesShouldSucceed() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game = new GameDto();
        game.setId(1L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 1));
        dto.setEndDate(LocalDate.of(2026, 12, 7));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/1",
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void modifyLoanWithOverlappingDatesShouldReturnError() {

        LoanDto dto = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(2L);

        GameDto game = new GameDto();
        game.setId(1L);

        dto.setCustomer(customer);
        dto.setGame(game);

        dto.setStartDate(LocalDate.of(2026, 12, 5));
        dto.setEndDate(LocalDate.of(2026, 12, 10));

        ResponseEntity<Void> response = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/2",
                HttpMethod.PUT,
                new HttpEntity<>(dto),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );
    }

    @Test
    public void saveLoanWithMoreThanTwoGamesShouldReturnError() {

        // Crear un segundo préstamo para el cliente 1
        LoanDto secondLoan = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game2 = new GameDto();
        game2.setId(2L);

        secondLoan.setCustomer(customer);
        secondLoan.setGame(game2);
        secondLoan.setStartDate(LocalDate.of(2026, 12, 1));
        secondLoan.setEndDate(LocalDate.of(2026, 12, 2));

        ResponseEntity<Void> firstResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(secondLoan),
                Void.class
        );

        assertEquals(HttpStatus.OK, firstResponse.getStatusCode());

        // Intentar crear un tercer préstamo para el mismo cliente
        LoanDto thirdLoan = new LoanDto();

        GameDto game3 = new GameDto();
        game3.setId(3L);

        thirdLoan.setCustomer(customer);
        thirdLoan.setGame(game3);
        thirdLoan.setStartDate(LocalDate.of(2026, 12, 1));
        thirdLoan.setEndDate(LocalDate.of(2026, 12, 2));

        ResponseEntity<Void> secondResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(thirdLoan),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                secondResponse.getStatusCode()
        );
    }

    @Test
    public void modifyLoanWithMoreThanTwoGamesShouldReturnError() {

        // Crear un segundo préstamo para el cliente 1
        LoanDto secondLoan = new LoanDto();

        CustomerDto customer = new CustomerDto();
        customer.setId(1L);

        GameDto game2 = new GameDto();
        game2.setId(2L);

        secondLoan.setCustomer(customer);
        secondLoan.setGame(game2);
        secondLoan.setStartDate(LocalDate.of(2026, 12, 1));
        secondLoan.setEndDate(LocalDate.of(2026, 12, 2));

        ResponseEntity<Void> createResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH,
                HttpMethod.PUT,
                new HttpEntity<>(secondLoan),
                Void.class
        );

        assertEquals(HttpStatus.OK, createResponse.getStatusCode());

        // Intentar modificar el préstamo 3 para asignarlo al cliente 1
        LoanDto modifiedLoan = new LoanDto();

        CustomerDto customer1 = new CustomerDto();
        customer1.setId(1L);

        GameDto game3 = new GameDto();
        game3.setId(3L);

        modifiedLoan.setCustomer(customer1);
        modifiedLoan.setGame(game3);
        modifiedLoan.setStartDate(LocalDate.of(2026, 12, 1));
        modifiedLoan.setEndDate(LocalDate.of(2026, 12, 2));

        ResponseEntity<Void> modifyResponse = restTemplate.exchange(
                LOCALHOST + port + SERVICE_PATH + "/3",
                HttpMethod.PUT,
                new HttpEntity<>(modifiedLoan),
                Void.class
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                modifyResponse.getStatusCode()
        );
    }


}