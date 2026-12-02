import {
  Hash,
  User,
  Wallet,
  CalendarCheck,
  CalendarX,
  Clock,
  RefreshCw,
  Coins,
} from "lucide-react";

import type { Account } from "../types/account.types";
import AccountStatusBadge from "./AccountStatusBadge";

interface AccountDetailsCardProps {
  account: Account;
}

const formatDate = (date: string | null) => {
  if (!date) return "Not available";

  return new Intl.DateTimeFormat("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  }).format(new Date(date));
};

const formatDateTime = (date: string | null) => {
  if (!date) return "Not available";

  return new Intl.DateTimeFormat("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date(date));
};

export default function AccountDetailsCard({
  account,
}: AccountDetailsCardProps) {
  return (
    <div className="account-details-card">

      {/* Account Profile */}

      <div className="account-details-profile">

        <div className="account-details-avatar">
          <Wallet size={25} />
        </div>

        <div>
          <h2>{account.accountRef}</h2>
          <p>{account.accountType.replace(/_/g, " ")}</p>
        </div>

        <AccountStatusBadge status={account.status} />

      </div>

      {/* Account Details */}

      <div className="account-details-grid">

        <div className="account-detail-item">
          <Hash size={19} />
          <div>
            <span>Account ID</span>
            <strong>{account.id}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <User size={19} />
          <div>
            <span>Customer Reference</span>
            <strong>{account.customerRef}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <Wallet size={19} />
          <div>
            <span>Account Reference</span>
            <strong>{account.accountRef}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <Coins size={19} />
          <div>
            <span>Currency</span>
            <strong>{account.currency}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <CalendarCheck size={19} />
          <div>
            <span>Opened On</span>
            <strong>{formatDate(account.openedOn)}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <CalendarX size={19} />
          <div>
            <span>Closed On</span>
            <strong>{formatDate(account.closedOn)}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <Clock size={19} />
          <div>
            <span>Created At</span>
            <strong>{formatDateTime(account.createdAt)}</strong>
          </div>
        </div>

        <div className="account-detail-item">
          <RefreshCw size={19} />
          <div>
            <span>Last Updated</span>
            <strong>{formatDateTime(account.updatedAt)}</strong>
          </div>
        </div>

      </div>
    </div>
  );
}
