import { useEffect, useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { ArrowLeft, UserPlus } from "lucide-react";
import { createEmployee } from "../api/employeeApi";
import { getAllDepartments } from "../../department/api/departmentApi";
import { getAllDesignations } from "../../designation/api/designationApi";
import EmployeeForm from "../components/EmployeeForm";
import type {
    CreateEmployeeRequest,
    DepartmentOption,
    DesignationOption,
} from "../types/employee.types";
import { getApiErrorMessage } from "../../../services/api/apiError";
// import "./EmployeeCreatePage.css";

export default function CreateEmployeePage() {
    const navigate = useNavigate();
    const [submitting, setSubmitting] = useState(false);
    const [loadingOptions, setLoadingOptions] = useState(true);
    const [error, setError] = useState("");
    const [optionsError, setOptionsError] = useState("");
    const [departments, setDepartments] = useState<DepartmentOption[]>([]);
    const [designations, setDesignations] = useState<DesignationOption[]>([]);

    // Load departments and designations

    useEffect(() => {
        const loadFormOptions = async () => {
            try {
                setLoadingOptions(true);
                setOptionsError("");
                const [departmentResponse, designationResponse] = await Promise.all([getAllDepartments(), getAllDesignations(),]);
                setDepartments(departmentResponse);
                setDesignations(designationResponse);
            } catch (err) {
                setOptionsError(getApiErrorMessage(err));
            } finally {
                setLoadingOptions(false);
            }
        };

        void loadFormOptions();
    }, []);

    // Create employee

    const handleCreateEmployee = async (
        values: CreateEmployeeRequest
    ) => {
        try {
            setSubmitting(true);
            setError("");
            await createEmployee(values);
            navigate("/employees", {replace: true, state: {successMessage: "Employee created successfully.",},});
        } catch (err) {
            setError(getApiErrorMessage(err));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="customer-create-page">
            {/* Page heading */}
            <div className="customer-create-heading">
                <div>
                    <Link
                        to="/employees"
                        className="customer-back-link"
                    >
                        <ArrowLeft size={16} />
                        Back to Employees
                    </Link>
                    <h1>Create Employee</h1>
                    <p>Add a new employee to the Stranger RegTech platform.</p>
                </div>
            </div>
            {/* Employee form card */}
            <section className="customer-create-card">
                <div className="customer-create-card-header">
                    <div className="customer-create-icon">
                        <UserPlus size={23} />
                    </div>
                    <div>
                        <h2>Employee Information</h2>
                        <p>
                            Enter employee details and assign a department
                            and designation.
                        </p>
                    </div>
                </div>

                {/* Form options loading */}
                {loadingOptions && (
                    <div className="customer-form-error">
                        Loading departments and designations...
                    </div>
                )}

                {/* Dropdown API error */}
                {optionsError && (
                    <div className="customer-form-error">
                        {optionsError}
                    </div>
                )}

                {/* Create employee API error */}

                {error && (
                    <div className="customer-form-error">
                        {error}
                    </div>
                )}

                {/* Employee form */}

                {!loadingOptions && !optionsError && (
                    <EmployeeForm
                        onSubmit={handleCreateEmployee}
                        submitting={submitting}
                        departments={departments}
                        designations={designations}
                    />
                )}

            </section>
        </div>
    );
}
