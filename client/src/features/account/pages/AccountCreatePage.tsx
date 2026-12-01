import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { ArrowLeft, UserPlus } from "lucide-react";
import { createAccount } from "../api/accountApi";
import AccountForm from "../components/AccountForm";
import type { CreateAccountRequest } from "../types/account.types";
import { getApiErrorMessage } from "../../../services/api/apiError";
import "./AccountCreatePage.css";
export default function AccountCreatePage() {

  const navigate = useNavigate();

  const [submitting, setSubmitting] = useState(false);

  const [error, setError] = useState("");

  const handleCreateAccount = async (
    values: CreateAccountRequest
  ) => {

    try {

      setSubmitting(true);
      setError("");

      await createAccount(values);

      navigate("/accounts", {
        replace: true,
        state: {
          successMessage: "Account created successfully.",
        },
      });

    } catch (err) {

      setError(getApiErrorMessage(err));

    } finally {

      setSubmitting(false);

    }
  };

  return (

    <div className="account-create-page">

      <div className="account-create-heading">

        <div>
          <Link to="/accounts" className="account-back-link">
            <ArrowLeft size={16} />
            Back to Accounts
          </Link>

          <h1>Create Account</h1>

          <p>
            Add a new account to the Stranger RegTech platform.
          </p>
        </div>

      </div>

      <section className="account-create-card">

        <div className="account-create-card-header">

          <div className="account-create-icon">
            <UserPlus size={23} />
          </div>

          <div>
            <h2>Account Information</h2>
            <p>Enter the account details below.</p>
          </div>

        </div>

        {error && (
          <div className="account-form-error">
            {error}
          </div>
        )}

        <AccountForm
          onSubmit={handleCreateAccount}
          submitting={submitting}
        />

      </section>

    </div>
  );
}
