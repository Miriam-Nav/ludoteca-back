package com.ccsw.tutorial.loan;

import com.ccsw.tutorial.loan.model.Loan;
import com.ccsw.tutorial.loan.model.LoanDto;
import com.ccsw.tutorial.common.pagination.PageableRequest;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.web.bind.annotation.*;
import com.ccsw.tutorial.loan.model.LoanSearchDto;
import org.springframework.http.HttpStatus;


import java.util.List;

@RestController
@RequestMapping("/loan")
@CrossOrigin(origins = "*")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @Autowired
    private ModelMapper mapper;

    @PostMapping
    public Page<LoanDto> findPage(@RequestBody LoanSearchDto dto) {

        Page<Loan> page = loanService.findPage(dto);

        List<LoanDto> loans = page.getContent().stream()
                .map(loan -> mapper.map(loan, LoanDto.class))
                .toList();

        return new PageImpl<>(
                loans,
                page.getPageable(),
                page.getTotalElements()
        );
    }

    @PutMapping({"", "/{id}"})
    public void save(
            @PathVariable(name = "id", required = false) Long id,
            @RequestBody LoanDto dto) {

        loanService.save(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) throws Exception {
        loanService.delete(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationException(IllegalArgumentException ex) {
        return ex.getMessage();
    }
}