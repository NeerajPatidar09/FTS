import { useEffect, useMemo, useState } from "react";

import { Users, RefreshCw, ChevronLeft, ChevronRight, AlertCircle, Plus, } from "lucide-react";
import { getEmployees } from "../api/employeeApi";
import type { Employee } from "../types/employee.types";
// import EmployeeFilters from "../components/EmployeeFilters";
import EmployeeTable from "../components/EmployeeTable";
import { getApiErrorMessage } from "../../../services/api/apiError";
import "./EmployeeListPage.css";
import { Link, useLocation } from "react-router-dom";
import { } from "lucide-react";
const PAGE_SIZE = 10;

export default function EmployeeListPage() {

  const [employees, setEmployees] = useState<Employee[]>([]);
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const location = useLocation();

  const successMessage = location.state?.successMessage as
    | string
    | undefined;

  // Fetch employees from Spring Boot
  useEffect(() => {
    {
      successMessage && (
        <div className="account-success-message">
          {successMessage}
        </div>
      )
    }
    const controller = new AbortController();
    const fetchEmployees = async () => {
      try {
        setLoading(true);
        setError("");
        const data = await getEmployees(controller.signal);
        setEmployees(data);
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

    fetchEmployees();
    return () => {
      controller.abort();
    };
  }, [reloadKey]);

  // Search employees
  const filteredEmployees = useMemo(() => {
    const keyword = search.trim().toLowerCase();
    if (!keyword) {
      return employees;
    }
    return employees.filter((account) => {
      return [
        account.employeeCode,
        account.firstName,
        account.lastName,
        account.status,
        account.phone,
      ].some((value) =>
        (value ?? "").toLowerCase().includes(keyword)
      );

    });

  }, [employees, search]);

  // Pagination
  const totalPages = Math.max(
    1,
    Math.ceil(filteredEmployees.length / PAGE_SIZE)
  );

  const paginatedEmployees = useMemo(() => {
    const startIndex = (currentPage - 1) * PAGE_SIZE;
    return filteredEmployees.slice(
      startIndex,
      startIndex + PAGE_SIZE
    );

  }, [filteredEmployees, currentPage]);

  const startRecord =
    filteredEmployees.length === 0
      ? 0
      : (currentPage - 1) * PAGE_SIZE + 1;

  const endRecord = Math.min(
    currentPage * PAGE_SIZE,
    filteredEmployees.length
  );

  const handleSearch = (value: string) => {
    setSearch(value);
    setCurrentPage(1);
  };

  return (

    <div className="account-page">

      {/* Page heading */}

      {/* <div className="account-page-header">

        <div>
          <h1>Employee Management</h1>

          <p>
            Manage and monitor your registered employees.
          </p>
        </div>

        <button
          className="account-refresh-button"
          onClick={() => setReloadKey((previous) => previous + 1)}
          disabled={loading}
        >
          <RefreshCw size={16} />
          Refresh
        </button>

      </div> */}


      <div className="account-page-header">

        <div>
          <h1>Employee Management</h1>

          <p>
            Manage and monitor your registered employees.
          </p>
        </div>

        <div className="account-header-actions">

          <button
            className="account-refresh-button"
            onClick={() => setReloadKey((previous) => previous + 1)}
            disabled={loading}
          >
            <RefreshCw size={16} />
            Refresh
          </button>

          <Link
            to="/employees/create"
            className="account-create-button"
          >
            <Plus size={17} />
            Create Employee
          </Link>

        </div>

      </div>


      {/* Employee summary */}

      <div className="account-summary">
        <div className="account-summary-icon"><Users size={24} /></div>
        <div>
          <span>Total Employees</span>
          <h2>
            {loading ? "..." : employees.length}
          </h2>
        </div>
      </div>

      {/* Employee listing */}

      <section className="account-list-card">
        <div className="account-list-header">
          <div>
            <h2>Employee List</h2>
            <p>
              View and search registered employees.
            </p>
          </div>
          <span className="account-count">
            {filteredEmployees.length} Records
          </span>
        </div>
        {/* <EmployeeFilters search={search} onSearchChange={handleSearch}/> */}
        {/* Loading */}

        {loading && (

          <div className="account-message">
            <RefreshCw size={23} className="loading-icon" />
            <p>Loading employees...</p>
          </div>

        )}

        {/* API Error */}

        {!loading && error && (

          <div className="account-error">

            <AlertCircle size={22} />

            <div>
              <strong>Unable to load employees</strong>
              <p>{error}</p>
            </div>

            <button
              onClick={() => setReloadKey((previous) => previous + 1)}
            >
              Retry
            </button>

          </div>

        )}

        {/* Employee Table */}

        {!loading && !error && (

          <>

            <EmployeeTable
              employees={paginatedEmployees}
            />

            {/* Pagination */}

            <div className="account-pagination">
              <span>
                Showing {startRecord}–{endRecord} of{" "}
                {filteredEmployees.length} employees
              </span>

              <div className="pagination-controls">
                <button
                  disabled={currentPage === 1}
                  onClick={() =>
                    setCurrentPage((previous) => previous - 1)
                  }
                  aria-label="Previous page"
                >
                  <ChevronLeft size={17} />
                </button>
                <span>
                  {currentPage} / {totalPages}
                </span>
                <button
                  disabled={currentPage >= totalPages}
                  onClick={() =>
                    setCurrentPage((previous) => previous + 1)
                  }
                  aria-label="Next page"
                >
                  <ChevronRight size={17} />
                </button>
              </div>
            </div>
          </>
        )}

      </section>

    </div>
  );
}
