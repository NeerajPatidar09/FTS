import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, RefreshCw } from "lucide-react";
import { getEmployeeByRef } from "../api/employeeApi";
import type { Employee } from "../types/employee.types";
import EmployeeDetailsCard from "../components/EmployeeDetailsCard";
import { getApiErrorMessage } from "../../../services/api/apiError";
import "./EmployeeCreatePage.css";

export default function EmployeeDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const [employee, setEmployee] = useState<Employee | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!id) {
      setError("Employee reference is missing.");
      setLoading(false);
      return;
    }
    const controller = new AbortController();
    const fetchEmployee = async () => {
      try {
        setLoading(true);
        setError("");
        const data = await getEmployeeByRef(
          id,
          controller.signal
        );
        setEmployee(data);
      } catch (err) {
        if (!controller.signal.aborted) {
          setError(getApiErrorMessage(err));
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    };
    fetchEmployee();
    return () => controller.abort();
  }, [id]);
  return (
    <div className="employee-create-page">
      <Link to="/employees" className="employee-back-link">
        <ArrowLeft size={16} />
        Back to Employees
      </Link>
      <div className="employee-create-heading">
        <div>
          <h1>Employee Details</h1>
          <p>View registered employee information.</p>
        </div>
      </div>
      {loading && (
        <div className="employee-message">
          <RefreshCw size={22} className="loading-icon" />
          Loading employee details...
        </div>
      )}
      {!loading && error && (
        <div className="employee-form-error">
          {error}
        </div>
      )}
      {!loading && !error && employee && (
        <EmployeeDetailsCard employee={employee} />
      )}

    </div>
  );
}
