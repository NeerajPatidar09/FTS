import axiosInstance from "../../../services/api/axiosInstance";

import type {LoginRequest, LoginResponse,} from "../types/auth.types";

export const loginApi = async (
  request: LoginRequest
): Promise<LoginResponse> => {
  const response = await axiosInstance.post<LoginResponse>(
    "/api/v1/auth/login",
    request
  );

  return response.data;
};

export interface RefreshTokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
}

export const refreshTokenApi = async (): Promise<RefreshTokenResponse> => {
  const response = await axiosInstance.post<RefreshTokenResponse>(
    "/api/v1/auth/refresh"
  );

  return response.data;
};
