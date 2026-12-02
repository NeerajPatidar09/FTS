import { useEffect, useMemo, useState } from "react";
import {
  Users,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  AlertCircle,
  Plus,
} from "lucide-react";

import { Link, useLocation } from "react-router-dom";
import { getCustomers } from "../api/customerApi";
import type { Customer } from "../types/customer.types";
import CustomerFilters from "../components/CustomerFilters";
import CustomerTable from "../components/CustomerTable";
import { getApiErrorMessage } from "../../../services/api/apiError";
import "./CustomerListPage.css";

const PAGE_SIZE = 10;
export default function CustomerListPage() {
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [search, setSearch] = useState("");
  // Backend pagination is zero-based
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const location = useLocation();

  const successMessage = location.state?.successMessage as
    | string
    | undefined;

  // Fetch customers with server-side pagination
  useEffect(() => {
    const controller = new AbortController();
    const fetchCustomers = async () => {
      try {
        setLoading(true);
        setError("");
        const data = await getCustomers(page, PAGE_SIZE, "id", "ASC", controller.signal);
        setCustomers(data.content);
        setTotalPages(data.totalPages);
        setTotalElements(data.totalElements);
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

    fetchCustomers();
    return () => {
      controller.abort();
    };
  }, [page, reloadKey]);

  // Client-side search within the currently loaded page
  const filteredCustomers = useMemo(() => {
    const keyword = search.trim().toLowerCase();
    if (!keyword) {
      return customers;
    }
    return customers.filter((customer) => {
      return [
        customer.customerRef,
        customer.firstName,
        customer.lastName,
        customer.fullName,
        customer.maskedEmail,
        customer.status,
      ].some((value) =>
        (value ?? "").toLowerCase().includes(keyword)
      );
    });

  }, [customers, search]);
  // Pagination information from backend
  const startRecord = totalElements === 0 ? 0 : page * PAGE_SIZE + 1;
  const endRecord = Math.min(
    (page + 1) * PAGE_SIZE,
    totalElements
  );

  // Search
  const handleSearch = (value: string) => {
    setSearch(value);
    setPage(0);
  };

  // Previous page
  const handlePreviousPage = () => {
    setPage((previous) => Math.max(0, previous - 1));
  };

  // Next page
  const handleNextPage = () => {
    setPage((previous) =>
      Math.min(totalPages - 1, previous + 1)
    );
  };

  // Refresh
  const handleRefresh = () => {
    setReloadKey((previous) => previous + 1);
  };

  return (

    <div className="customer-page">
      {/* Page Header */}
      <div className="customer-page-header">
        <div>
          <h1>Customer Management</h1>
          <p>Manage and monitor your registered customers.</p>
        </div>
        <div className="customer-header-actions">
          <button className="customer-refresh-button" onClick={handleRefresh} disabled={loading}><RefreshCw size={16} /> Refresh </button>
          <Link to="/customers/create" className="customer-create-button"><Plus size={17} /> Create Customer </Link>
        </div>
      </div>

      {/* Success Message */}
      {successMessage && (
        <div className="customer-success-message">{successMessage}</div>
      )}

      {/* Customer Summary */}
      <div className="customer-summary">
        <div className="customer-summary-icon">
          <Users size={24} />
        </div>
        <div>
          <span>Total Customers</span>
          <h2>{loading ? "..." : totalElements}</h2>
        </div>
      </div>

      {/* Customer Listing */}
      <section className="customer-list-card">
        <div className="customer-list-header">
          <div>
            <h2>Customer List</h2>
            <p>View and search registered customers.</p>
          </div>
          <span className="customer-count">{totalElements} Records</span>
        </div>

        {/* Search Filters */}
        <CustomerFilters search={search} onSearchChange={handleSearch}/>
        {/* Loading */}
        {loading && (
          <div className="customer-message">
            <RefreshCw size={23} className="loading-icon" />
            <p>Loading customers...</p>
          </div>
        )}

        {/* API Error */}
        {!loading && error && (
          <div className="customer-error">
            <AlertCircle size={22} />
            <div>
              <strong>Unable to load customers</strong>
              <p>{error}</p>
            </div>
            <button onClick={handleRefresh}>Retry</button>
          </div>
        )}

        {/* Customer Table */}
        {!loading && !error && (
          <>
            <CustomerTable customers={filteredCustomers} />
            {/* Server-side Pagination */}
            <div className="customer-pagination">
              <span>
                Showing {startRecord}–{endRecord} of{" "}
                {totalElements} customers
              </span>
              <div className="pagination-controls">
                <button
                  disabled={page === 0 || loading}
                  onClick={handlePreviousPage}
                  aria-label="Previous page"
                >
                  <ChevronLeft size={17} />
                </button>
                <span>
                  {totalPages === 0 ? 0 : page + 1}
                  {" / "}
                  {totalPages}
                </span>
                <button
                  disabled={
                    page >= totalPages - 1 ||
                    totalPages === 0 ||
                    loading
                  }
                  onClick={handleNextPage}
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
