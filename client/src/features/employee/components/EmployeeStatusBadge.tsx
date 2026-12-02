interface EmployeeStatusBadgeProps {
  status: string;
}

export default function EmployeeStatusBadge({
  status,
}: EmployeeStatusBadgeProps) {

  const normalizedStatus = status?.toUpperCase() ?? "UNKNOWN";

  const statusClass =
    normalizedStatus === "ACTIVE"
      ? "status-active"
      : normalizedStatus === "INACTIVE"
      ? "status-closed"
      : normalizedStatus === "ON_LEAVE"
      ? "status-frozen"
      : normalizedStatus === "TERMINATED"
      ? "status-blocked"
      : "status-unknown";

  return (
    <span className={`account-status ${statusClass}`}>
      <span className="status-dot" />
      {normalizedStatus}
    </span>
  );
}
