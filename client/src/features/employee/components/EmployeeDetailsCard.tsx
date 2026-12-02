import { Mail, User, Hash, CalendarCheck } from "lucide-react";
import type { Employee } from "../types/employee.types";
import EmployeeStatusBadge from "./EmployeeStatusBadge";

interface EmployeeDetailsCardProps {
  employee: Employee;
}

export default function EmployeeDetailsCard({
  employee,
}: EmployeeDetailsCardProps) {

  return (

    <div className="employee-details-card">

      <div className="employee-details-profile">

        <div className="employee-details-avatar">
          {employee.firstName?.charAt(0).toUpperCase()}
        </div>

        <div>
          <h2>{employee.firstName} {employee.lastName}</h2>
          <p>{employee.employeeCode}</p>
        </div>

        <EmployeeStatusBadge status={employee.status} />

      </div>

      <div className="employee-details-grid">

        <div className="employee-detail-item">
          <User size={19} />
          <div>
            <span>First Name</span>
            <strong>{employee.firstName}</strong>
          </div>
        </div>

        <div className="employee-detail-item">
          <User size={19} />
          <div>
            <span>Last Name</span>
            <strong>{employee.lastName}</strong>
          </div>
        </div>

        <div className="employee-detail-item">
          <Mail size={19} />
          <div>
            <span>Email Address</span>
            <strong>{employee.email}</strong>
          </div>
        </div>

        <div className="employee-detail-item">
          <Hash size={19} />
          <div>
            <span>Employee ID</span>
            <strong>{employee.id}</strong>
          </div>
        </div>

        <div className="employee-detail-item">
          <CalendarCheck size={19} />
          <div>
            <span>Employee Reference</span>
            <strong>{employee.employeeCode}</strong>
          </div>
        </div>

      </div>

    </div>
  );
}
