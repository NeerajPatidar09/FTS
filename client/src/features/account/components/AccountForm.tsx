
// import { useState } from "react";
// import { Save, RotateCcw } from "lucide-react";

// import type { CreateAccountRequest } from "../types/account.types";

// interface AccountFormProps {
//   onSubmit: (values: CreateAccountRequest) => Promise<void>;
//   submitting: boolean;
// }

// const initialValues: CreateAccountRequest = {
//   accountRef: "",
//   customerRef: "",
//   accountType: "",
//   currency: "",
//   openedOn: "",
// };

// export default function AccountForm({
//   onSubmit,
//   submitting,
// }: AccountFormProps) {

//   const [values, setValues] = useState(initialValues);

//   const [validationError, setValidationError] = useState("");

//   const handleChange = (
//     event: React.ChangeEvent<HTMLInputElement>
//   ) => {

//     const { name, value } = event.target;

//     setValues((previous) => ({
//       ...previous,
//       [name]: value,
//     }));

//     setValidationError("");
//   };

//   const handleSubmit = async (
//     event: React.FormEvent<HTMLFormElement>
//   ) => {

//     event.preventDefault();

//     if (
//       !values.accountRef.trim() ||
//       !values.firstName.trim() ||
//       !values.lastName.trim() ||
//       !values.email.trim()
//     ) {
//       setValidationError("Please fill in all required fields.");
//       return;
//     }

//     const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

//     if (!emailPattern.test(values.email.trim())) {
//       setValidationError("Please enter a valid email address.");
//       return;
//     }

//     await onSubmit({
//       accountRef: values.accountRef.trim(),
//       firstName: values.firstName.trim(),
//       lastName: values.lastName.trim(),
//       email: values.email.trim(),
//     });
//   };

//   const handleReset = () => {
//     setValues(initialValues);
//     setValidationError("");
//   };

//   return (
//     <form className="account-form" onSubmit={handleSubmit}>

//       <div className="account-form-grid">

//         <div className="form-group">
//           <label htmlFor="accountRef">
//             Account Reference *
//           </label>

//           <input
//             id="accountRef"
//             name="accountRef"
//             value={values.accountRef}
//             onChange={handleChange}
//             placeholder="CUST-1008"
//             required
//             maxLength={50}
//           />
//         </div>

//         <div className="form-group">
//           <label htmlFor="firstName">
//             First Name *
//           </label>

//           <input
//             id="firstName"
//             name="firstName"
//             value={values.firstName}
//             onChange={handleChange}
//             placeholder="Enter first name"
//             required
//             maxLength={100}
//           />
//         </div>

//         <div className="form-group">
//           <label htmlFor="lastName">
//             Last Name *
//           </label>

//           <input
//             id="lastName"
//             name="lastName"
//             value={values.lastName}
//             onChange={handleChange}
//             placeholder="Enter last name"
//             required
//             maxLength={100}
//           />
//         </div>

//         <div className="form-group">
//           <label htmlFor="email">
//             Email Address *
//           </label>

//           <input
//             id="email"
//             name="email"
//             type="email"
//             value={values.email}
//             onChange={handleChange}
//             placeholder="example@gmail.com"
//             required
//             maxLength={254}
//           />
//         </div>

//       </div>

//       {validationError && (
//         <div className="account-form-error">
//           {validationError}
//         </div>
//       )}

//       <div className="account-form-actions">

//         <button
//           type="button"
//           className="account-reset-button"
//           onClick={handleReset}
//           disabled={submitting}
//         >
//           <RotateCcw size={16} />
//           Reset
//         </button>

//         <button
//           type="submit"
//           className="account-submit-button"
//           disabled={submitting}
//         >
//           <Save size={16} />
//           {submitting ? "Creating..." : "Create Account"}
//         </button>

//       </div>

//     </form>
//   );
// }


import { useState } from "react";
import { Save, RotateCcw } from "lucide-react";

import type { CreateAccountRequest } from "../types/account.types";
import "../../../styles/global.css"
interface AccountFormProps {
  onSubmit: (values: CreateAccountRequest) => Promise<void>;
  submitting: boolean;
}

const initialValues: CreateAccountRequest = {
  accountRef: "",
  customerRef: "",
  accountType: "",
  currency: "INR",
  openedOn: new Date().toISOString().split("T")[0],
};

export default function AccountForm({
  onSubmit,
  submitting,
}: AccountFormProps) {

  const [values, setValues] = useState(initialValues);
  const [validationError, setValidationError] = useState("");

  const handleChange = (
    event: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    const { name, value } = event.target;

    setValues((previous) => ({
      ...previous,
      [name]: value,
    }));

    setValidationError("");
  };

  const handleSubmit = async (
    event: React.FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    if (
      !values.accountRef.trim() ||
      !values.customerRef.trim() ||
      !values.accountType ||
      !values.currency.trim() ||
      !values.openedOn
    ) {
      setValidationError("Please fill in all required fields.");
      return;
    }

    const accountRefPattern = /^[A-Za-z0-9_-]+$/;

    if (!accountRefPattern.test(values.accountRef.trim())) {
      setValidationError(
        "Account reference can contain letters, numbers, hyphens and underscores only."
      );
      return;
    }

    if (values.accountRef.trim().length > 64) {
      setValidationError("Account reference cannot exceed 64 characters.");
      return;
    }

    if (!/^[A-Z]{3}$/.test(values.currency.trim())) {
      setValidationError(
        "Currency must be a 3-letter uppercase code (e.g. INR, USD)."
      );
      return;
    }

    try {
      await onSubmit({
        accountRef: values.accountRef.trim(),
        customerRef: values.customerRef.trim(),
        accountType: values.accountType,
        currency: values.currency.trim(),
        openedOn: values.openedOn,
      });
    } catch {
      // Error handling is managed by the parent component.
    }
  };

  const handleReset = () => {
    setValues(initialValues);
    setValidationError("");
  };

  return (
    <form className="account-form" onSubmit={handleSubmit}>

      <div className="account-form-grid">

        {/* Account Reference */}
        <div className="create-field">
          <label htmlFor="accountRef">
            Account Reference <span>*</span>
          </label>

          <input
            id="accountRef"
            name="accountRef"
            value={values.accountRef}
            onChange={handleChange}
            placeholder="ACC-1008"
            required
            maxLength={64}
          />
        </div>

        {/* Customer Reference */}
        <div className="create-field">
          <label htmlFor="customerRef">
            Customer Reference <span>*</span>
          </label>

          <input
            id="customerRef"
            name="customerRef"
            value={values.customerRef}
            onChange={handleChange}
            placeholder="CUST-1008"
            required
          />
        </div>

        {/* Account Type */}
        <div className="create-field">
          <label htmlFor="accountType">
            Account Type <span>*</span>
          </label>

          <select
            id="accountType"
            name="accountType"
            value={values.accountType}
            onChange={handleChange}
            required
          >
            <option value="">Select account type</option>
            <option value="SAVINGS">Savings</option>
            <option value="CURRENT">Current</option>
            <option value="WALLET">Wallet</option>
            <option value="CREDIT">Credit</option>
            <option value="OTHER">Other</option>
          </select>
        </div>

        {/* Currency */}
        <div className="create-field">
          <label htmlFor="currency">
            Currency <span>*</span>
          </label>

          <select
            id="currency"
            name="currency"
            value={values.currency}
            onChange={handleChange}
            required
          >
            <option value="INR">INR - Indian Rupee</option>
            <option value="USD">USD - US Dollar</option>
            <option value="EUR">EUR - Euro</option>
            <option value="GBP">GBP - British Pound</option>
          </select>
        </div>

        {/* Opening Date */}
        <div className="create-field">
          <label htmlFor="openedOn">
            Opening Date <span>*</span>
          </label>

          <input
            id="openedOn"
            name="openedOn"
            type="date"
            value={values.openedOn}
            onChange={handleChange}
            required
          />
        </div>

      </div>

      {validationError && (
        <div className="account-form-error">
          {validationError}
        </div>
      )}

      <div className="account-form-actions">

        <button
          type="button"
          className="account-reset-button"
          onClick={handleReset}
          disabled={submitting}
        >
          <RotateCcw size={16} />
          Reset
        </button>

        <button
          type="submit"
          className="account-submit-button"
          disabled={submitting}
        >
          <Save size={16} />
          {submitting ? "Creating..." : "Create Account"}
        </button>

      </div>

    </form>
  );
}
