package com.example.employees.repository;

import com.example.employees.model.Employee;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public EmployeeRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Employee> findAll() {
        String sql = "SELECT id, first_name, last_name, email, position, salary, hire_date FROM employees ORDER BY id";
        return jdbcTemplate.query(sql, new EmployeeRowMapper());
    }

    public Optional<Employee> findById(Long id) {
        String sql = "SELECT id, first_name, last_name, email, position, salary, hire_date FROM employees WHERE id = :id";
        List<Employee> result = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), new EmployeeRowMapper());
        return result.stream().findFirst();
    }

    public Employee create(Employee employee) {
        String sql = "INSERT INTO employees (first_name, last_name, email, position, salary, hire_date) " +
                "VALUES (:firstName, :lastName, :email, :position, :salary, :hireDate)";
        MapSqlParameterSource params = toParams(employee);
        KeyHolder holder = new GeneratedKeyHolder();
        jdbcTemplate.update(sql, params, holder, new String[]{"id"});
        Number key = holder.getKey();
        if (key != null) {
            employee.setId(key.longValue());
        }
        return employee;
    }

    public boolean update(Employee employee) {
        String sql = "UPDATE employees SET first_name = :firstName, last_name = :lastName, email = :email, " +
                "position = :position, salary = :salary, hire_date = :hireDate WHERE id = :id";
        MapSqlParameterSource params = toParams(employee);
        params.addValue("id", employee.getId());
        return jdbcTemplate.update(sql, params) > 0;
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM employees WHERE id = :id";
        return jdbcTemplate.update(sql, new MapSqlParameterSource("id", id)) > 0;
    }

    private MapSqlParameterSource toParams(Employee employee) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("firstName", employee.getFirstName());
        params.addValue("lastName", employee.getLastName());
        params.addValue("email", employee.getEmail());
        params.addValue("position", employee.getPosition());
        params.addValue("salary", employee.getSalary());
        params.addValue("hireDate", employee.getHireDate());
        return params;
    }

    private static class EmployeeRowMapper implements RowMapper<Employee> {
        @Override
        public Employee mapRow(ResultSet rs, int rowNum) throws SQLException {
            Employee employee = new Employee();
            employee.setId(rs.getLong("id"));
            employee.setFirstName(rs.getString("first_name"));
            employee.setLastName(rs.getString("last_name"));
            employee.setEmail(rs.getString("email"));
            employee.setPosition(rs.getString("position"));
            employee.setSalary(rs.getBigDecimal("salary"));
            java.sql.Date hireDate = rs.getDate("hire_date");
            employee.setHireDate(hireDate != null ? hireDate.toLocalDate() : null);
            return employee;
        }
    }
}
