
import { useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import { Save, RotateCcw } from "lucide-react";

import type {
  CreateEmployeeRequest,
  DepartmentOption,
  DesignationOption,
} from "../types/employee.types";

interface EmployeeFormProps {
  onSubmit: (values: CreateEmployeeRequest) => Promise<void>;
  submitting: boolean;
  departments: DepartmentOption[];
  designations: DesignationOption[];
}

interface EmployeeFormValues {
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  departmentId: number | "";
  designationId: number | "";
  joiningDate: string;
}

const initialValues: EmployeeFormValues = {
  employeeCode: "",
  firstName: "",
  lastName: "",
  email: "",
  phone: "",
  departmentId: "",
  designationId: "",
  joiningDate: "",
};

export default function EmployeeForm({
  onSubmit,
  submitting,
  departments,
  designations,
}: EmployeeFormProps) {
  const [values, setValues] = useState<EmployeeFormValues>({
    ...initialValues,
  });

  const [validationError, setValidationError] = useState("");

  const handleChange = (
    event: ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    const { name, value } = event.target;

    setValues((previous) => ({
      ...previous,
      [name]:
        name === "departmentId" || name === "designationId"
          ? value === ""
            ? ""
            : Number(value)
          : value,
    }));

    setValidationError("");
  };

  const handleSubmit = async (
    event: FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (
      !values.employeeCode.trim() ||
      !values.firstName.trim() ||
      !values.lastName.trim() ||
      !values.email.trim() ||
      !values.phone.trim() ||
      !values.departmentId ||
      !values.designationId
    ) {
      setValidationError("Please fill in all required fields.");
      return;
    }

    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(values.email.trim())) {
      setValidationError("Please enter a valid email address.");
      return;
    }

    const phonePattern = /^[0-9+() -]{7,20}$/;

    if (!phonePattern.test(values.phone.trim())) {
      setValidationError(
        "Please enter a valid phone number (7–20 characters)."
      );
      return;
    }

    if (
      !departments.some(
        (department) => department.id === values.departmentId
      )
    ) {
      setValidationError("Please select a valid department.");
      return;
    }

    if (
      !designations.some(
        (designation) => designation.id === values.designationId
      )
    ) {
      setValidationError("Please select a valid designation.");
      return;
    }

    await onSubmit({
      employeeCode: values.employeeCode.trim(),
      firstName: values.firstName.trim(),
      lastName: values.lastName.trim(),
      email: values.email.trim(),
      phone: values.phone.trim(),
      departmentId: values.departmentId,
      designationId: values.designationId,
      joiningDate: values.joiningDate || null,
    });
  };

  const handleReset = () => {
    setValues({ ...initialValues });
    setValidationError("");
  };

  return (
    <form className="customer-form" onSubmit={handleSubmit}>
      <div className="customer-form-grid">

        {/* Employee Code */}

        <div className="form-group">
          <label htmlFor="employeeCode">
            Employee Code *
          </label>

          <input
            id="employeeCode"
            name="employeeCode"
            value={values.employeeCode}
            onChange={handleChange}
            placeholder="EMP-1001"
            required
            maxLength={50}
          />
        </div>

        {/* First Name */}

        <div className="form-group">
          <label htmlFor="firstName">
            First Name *
          </label>

          <input
            id="firstName"
            name="firstName"
            value={values.firstName}
            onChange={handleChange}
            placeholder="Enter first name"
            required
            maxLength={100}
          />
        </div>

        {/* Last Name */}

        <div className="form-group">
          <label htmlFor="lastName">
            Last Name *
          </label>

          <input
            id="lastName"
            name="lastName"
            value={values.lastName}
            onChange={handleChange}
            placeholder="Enter last name"
            required
            maxLength={100}
          />
        </div>

        {/* Email */}

        <div className="form-group">
          <label htmlFor="email">
            Email Address *
          </label>

          <input
            id="email"
            name="email"
            type="email"
            value={values.email}
            onChange={handleChange}
            placeholder="employee@example.com"
            required
            maxLength={254}
          />
        </div>

        {/* Phone */}

        <div className="form-group">
          <label htmlFor="phone">
            Phone Number *
          </label>

          <input
            id="phone"
            name="phone"
            type="tel"
            value={values.phone}
            onChange={handleChange}
            placeholder="+91 9876543210"
            required
            minLength={7}
            maxLength={20}
          />
        </div>

        {/* Department */}

        <div className="form-group">
          <label htmlFor="departmentId">
            Department *
          </label>

          <select
            id="departmentId"
            name="departmentId"
            value={values.departmentId}
            onChange={handleChange}
            required
            disabled={departments.length === 0}
          >
            <option value="">
              {departments.length === 0
                ? "No departments available"
                : "Select department"}
            </option>

            {departments.map((department) => (
              <option
                key={department.id}
                value={department.id}
              >
                {department.departmentName} (
                {department.departmentCode})
              </option>
            ))}
          </select>
        </div>

        {/* Designation */}

        <div className="form-group">
          <label htmlFor="designationId">
            Designation *
          </label>

          <select
            id="designationId"
            name="designationId"
            value={values.designationId}
            onChange={handleChange}
            required
            disabled={designations.length === 0}
          >
            <option value="">
              {designations.length === 0
                ? "No designations available"
                : "Select designation"}
            </option>

            {designations.map((designation) => (
              <option
                key={designation.id}
                value={designation.id}
              >
                {designation.designationName} (
                {designation.designationCode})
              </option>
            ))}
          </select>
        </div>

        {/* Joining Date */}

        <div className="form-group">
          <label htmlFor="joiningDate">
            Joining Date
          </label>

          <input
            id="joiningDate"
            name="joiningDate"
            type="date"
            value={values.joiningDate}
            onChange={handleChange}
          />
        </div>

      </div>

      {/* Validation Error */}

      {validationError && (
        <div className="customer-form-error">
          {validationError}
        </div>
      )}

      {/* Actions */}

      <div className="customer-form-actions">

        <button
          type="button"
          className="customer-reset-button"
          onClick={handleReset}
          disabled={submitting}
        >
          <RotateCcw size={16} />
          Reset
        </button>

        <button
          type="submit"
          className="customer-submit-button"
          disabled={submitting}
        >
          <Save size={16} />

          {submitting ? "Creating..." : "Create Employee"}
        </button>

      </div>
    </form>
  );
}
