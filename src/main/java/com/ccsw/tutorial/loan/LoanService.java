package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import com.ccsw.tutorial.loan.model.LoanDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.ccsw.tutorial.loan.model.LoanSearchDto;

public interface LoanService {

    Page<Loan> findPage(LoanSearchDto dto);

    void save(Long id, LoanDto dto);

    void delete(Long id) throws Exception;
}