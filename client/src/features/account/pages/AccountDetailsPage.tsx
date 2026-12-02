
import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, RefreshCw } from "lucide-react";
import { getAccountByRef } from "../api/accountApi";
import type { Account } from "../types/account.types";
import AccountDetailsCard from "../components/AccountDetailsCard";
import { getApiErrorMessage } from "../../../services/api/apiError";
import "./AccountCreatePage.css";

export default function AccountDetailsPage() {

  const { id } = useParams<{ id: string }>();
  const [account, setAccount] = useState<Account | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!id) {
      setError("Account reference is missing.");
      setLoading(false);
      return;
    }

    const controller = new AbortController();

    const fetchAccount = async () => {

      try {

        setLoading(true);
        setError("");

        const data = await getAccountByRef(
          id,
          controller.signal
        );

        setAccount(data);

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

    fetchAccount();

    return () => controller.abort();

  }, [id]);

  return (

    <div className="account-create-page">

      <Link to="/accounts" className="account-back-link">
        <ArrowLeft size={16} />
        Back to Accounts
      </Link>

      <div className="account-create-heading">
        <div>
          <h1>Account Details</h1>
          <p>View registered account information.</p>
        </div>
      </div>

      {loading && (
        <div className="account-message">
          <RefreshCw size={22} className="loading-icon" />
          Loading account details...
        </div>
      )}

      {!loading && error && (
        <div className="account-form-error">
          {error}
        </div>
      )}

      {!loading && !error && account && (
        <AccountDetailsCard account={account} />
      )}

    </div>
  );
}
