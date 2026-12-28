package com.mits.student_placment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.mits.student_placment.model.Company;
import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByCompanyNameContainingIgnoreCase(String companyName);

}