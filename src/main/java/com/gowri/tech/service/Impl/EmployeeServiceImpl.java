package com.gowri.tech.service.Impl;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.List;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.gowri.tech.entity.EmployeesTable;
import com.gowri.tech.repo.EmployeesTableRepository;
import com.gowri.tech.service.EmployeeService;
import jakarta.transaction.Transactional;

/**
 * Service implementation for employee operations.
 *
 * @author NaveenWodeyar
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Autowired
    private EmployeesTableRepository employeesTableRepository;

    @Override
    @Transactional
    public void saveEmpLoyee(EmployeesTable request) {
        log.info("Start persist employee record: {}", System.currentTimeMillis());
        employeesTableRepository.save(request);
    }

    @Override
    @Transactional
    public List<EmployeesTable> empList() {
        log.info("Fetching Employee List");
        return employeesTableRepository.findAll();
    }

    @Override
    @Transactional
    public String deleteEmp(Integer empId) {
        employeesTableRepository.deleteById(empId);
        log.warn("Employee record with {} deleted", empId);
        return "Employee with Id " + empId + " deleted successfully";
    }

    @Override
    @Transactional
    public EmployeesTable editEmp(EmployeesTable employee, Integer empId) {
        return null;
    }

    /**
     * Writes employee records to a character destination using try-with-resources
     * so the buffered writer flushes and closes even if formatting fails.
     */
    public void writeEmployeesCsv(Writer out) throws IOException {
        List<EmployeesTable> employees = employeesTableRepository.findAll();

        // Only the I/O wrapper is AutoCloseable; the repository stays Spring-managed.
        try (BufferedWriter writer = new BufferedWriter(out)) {
            writer.write("id");
            writer.newLine();
            for (EmployeesTable emp : employees) {
                writer.write(String.valueOf(emp.getEmpId())); // Adjust getter to match EmployeesTable
                writer.newLine();
            }
        }
    }
}