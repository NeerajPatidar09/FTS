import axiosInstance from "../../../services/api/axiosInstance";
import type { AlertDashboardSummary } from "../types/alertDashboard.types";

export const getAlertDashboardSummary = async (): Promise<AlertDashboardSummary> => {
  const response = await axiosInstance.get<AlertDashboardSummary>(
    "/api/v1/alerts/dashboard/summary"
  );

  return response.data;
};
