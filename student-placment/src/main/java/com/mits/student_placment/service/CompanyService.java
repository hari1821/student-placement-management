package com.mits.student_placment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mits.student_placment.model.Company;
import com.mits.student_placment.repository.CompanyRepository;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company addCompany(Company company) {
        return companyRepository.save(company);
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
    }

    public Company updateCompany(Long id, Company updatedCompany) {

        Company company = getCompanyById(id);

        company.setCompanyName(updatedCompany.getCompanyName());
        company.setIndustry(updatedCompany.getIndustry());
        company.setLocation(updatedCompany.getLocation());
        company.setWebsite(updatedCompany.getWebsite());
        company.setDescription(updatedCompany.getDescription());
        company.setHrEmail(updatedCompany.getHrEmail());
        company.setContactNumber(updatedCompany.getContactNumber());

        return companyRepository.save(company);
    }

    public void deleteCompany(Long id) {

        Company company = getCompanyById(id);

        companyRepository.delete(company);
    }

    public List<Company> searchCompanies(String name) {
        return companyRepository.findByCompanyNameContainingIgnoreCase(name);
    }
}