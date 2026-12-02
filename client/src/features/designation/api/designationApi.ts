import axiosInstance from "../../../services/api/axiosInstance";

import type {
  Designation,
  DesignationRequest,
  DesignationListResponse,
} from "../types/designation.types";

// GET all designations
export const getAllDesignations =
  async (): Promise<DesignationListResponse> => {

    const response = await axiosInstance.get<Designation[]>(
      "/api/v1/designations"
    );

    return response.data;
  };

// POST create designation
export const createDesignation = async (
  request: DesignationRequest
): Promise<Designation | null> => {

  const response = await axiosInstance.post<Designation | null>(
    "/api/v1/designations",
    request
  );

  return response.data ?? null;
};

// PUT update designation
export const updateDesignation = async (
  id: number,
  request: DesignationRequest
): Promise<Designation | null> => {

  const response = await axiosInstance.put<Designation | null>(
    `/api/v1/designations/${id}`,
    request
  );

  return response.data ?? null;
};

// PATCH deactivate designation
export const deactivateDesignation = async (
  id: number
): Promise<void> => {

  await axiosInstance.patch(
    `/api/v1/designations/${id}/deactivate`
  );
};
