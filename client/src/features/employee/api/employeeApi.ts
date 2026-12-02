import axiosInstance from "../../../services/api/axiosInstance";
import type {Employee, CreateEmployeeRequest } from "../types/employee.types";

export const getEmployees = async (
  signal?: AbortSignal
): Promise<Employee[]> => {

  const response = await axiosInstance.get<Employee[]>(
    "/api/v1/employees",
    { signal }
  );

  return response.data;
};

// CREATE CUSTOMER

export const createEmployee = async (
  values: CreateEmployeeRequest
) => {
  const response = await axiosInstance.post(
    "/api/v1/employees",
    values
  );

  return response.data;
};

// GET CUSTOMER BY CUSTOMER REFERENCE
export const getEmployeeByRef = async (
  id: string,
  signal?: AbortSignal
): Promise<Employee> => {

  const response = await axiosInstance.get<Employee>(
    `/api/v1/employees/${encodeURIComponent(id)}`,
    { signal }
  );

  return response.data;
};
