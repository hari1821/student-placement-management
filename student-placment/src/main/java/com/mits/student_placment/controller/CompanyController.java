package com.mits.student_placment.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.mits.student_placment.model.Company;
import com.mits.student_placment.service.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // ADD COMPANY
    @PostMapping
    public Company addCompany(@Valid @RequestBody Company company) {
        return companyService.addCompany(company);
    }

    // GET ALL COMPANIES
    @GetMapping
    public List<Company> getAllCompanies() {
        return companyService.getAllCompanies();
    }

    // GET COMPANY BY ID
    @GetMapping("/{id}")
    public Company getCompanyById(@PathVariable Long id) {
        return companyService.getCompanyById(id);
    }

    // UPDATE COMPANY
    @PutMapping("/{id}")
    public Company updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody Company company) {

        return companyService.updateCompany(id, company);
    }

    // DELETE COMPANY
    @DeleteMapping("/{id}")
    public String deleteCompany(@PathVariable Long id) {

        companyService.deleteCompany(id);

        return "Company deleted successfully";
    }

    // SEARCH COMPANIES
    @GetMapping("/search")
    public List<Company> searchCompanies(@RequestParam String name) {
        return companyService.searchCompanies(name);
    }
}