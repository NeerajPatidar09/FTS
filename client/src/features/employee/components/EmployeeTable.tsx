import type { Employee } from "../types/employee.types";
import { Link } from "react-router-dom";
import EmployeeStatusBadge from "./EmployeeStatusBadge";

interface EmployeeTableProps {
  employees: Employee[];
}

export default function EmployeeTable({
  employees,
}: EmployeeTableProps) {

  return (
    <div className="employee-table-wrapper">
      <table className="employee-table">

        <thead>
          <tr>
            <th>Employee</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Department Name</th>
            <th>Designation Name</th>
            <th>Status</th>
            <th>Joining Date</th>
          </tr>
        </thead>

        <tbody>

          {employees.length > 0 ? (
            employees.map((employee) => (
              <tr key={employee.id}>
                <td>
                  <div className="customer-name-cell">
                    <div className="customer-avatar">
                      {(employee.firstName?.charAt(0) ?? "C").toUpperCase()}
                    </div>

                    <div className="customer-name-info">
                      <Link to={`/employees/${encodeURIComponent(employee.id)}`}
                        className="customer-name-link">
                        {`${employee.firstName} ${employee.lastName}`}</Link>
                      <span>ID: {employee.id}</span>
                    </div>
                  </div>
                </td>

                {/* <td>
                  <span className="employee-reference">
                    {employee.employeeRef}
                  </span>
                </td> */}

                <td>
                  <span className="employee-email">
                    {employee.email}
                  </span>
                </td>

                <td>
                  <span className="employee-email">
                    {employee.phone}
                  </span>
                </td>
                <td>
                  <span className="employee-email">
                    {employee.departmentName}
                  </span>
                </td>
                <td>
                  <span className="employee-email">
                    {employee.designationName}
                  </span>
                </td>

                <td>
                  <EmployeeStatusBadge
                    status={employee.status}
                  />
                </td>

                <td>
                  <span className="employee-email">
                    {employee.joiningDate}
                  </span>
                </td>
              </tr>

            ))

          ) : (

            <tr>
              <td colSpan={4} className="employee-empty">
                No employees found.
              </td>
            </tr>

          )}
        </tbody>
      </table>
    </div>
  );
}
