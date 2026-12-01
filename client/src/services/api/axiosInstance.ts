// import axios from "axios";
// import { getAuthSession } from "../../utils/storage";

// const axiosInstance = axios.create({
//   baseURL: import.meta.env.VITE_API_BASE_URL,
//   headers: {
//     "Content-Type": "application/json",
//     Accept: "application/json",
//   },
// });
// axiosInstance.interceptors.request.use(
//   (config) => {
//     const auth = getAuthSession();
//     if (auth && "accessToken" in auth && auth.accessToken) {
//       config.headers.Authorization = `${auth.tokenType || "Bearer"
//         } ${auth.accessToken}`;
//     } else {
//       delete config.headers.Authorization;
//     }
//     return config;
//   },
//   (error) => Promise.reject(error)
// );

// export default axiosInstance; 

import axios from "axios";
import type { InternalAxiosRequestConfig } from "axios";

import {
  getAuthSession,
  saveAuthSession,
  clearAuthSession,
} from "../../utils/storage";

import type { LoginSuccessResponse } from "../../features/auth/types/auth.types";

interface RefreshTokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number; // Seconds
}

interface RetryConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
  },
});

// Use plain Axios for refresh so the refresh request does not
// pass through this instance's response interceptor.
const refreshClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
  },
});

let isRefreshing = false;

let failedQueue: Array<{
  resolve: (token: string) => void;
  reject: (error: unknown) => void;
}> = [];

const processQueue = (
  error: unknown,
  token: string | null = null
) => {
  failedQueue.forEach((request) => {
    if (error) {
      request.reject(error);
    } else if (token) {
      request.resolve(token);
    }
  });

  failedQueue = [];
};

const publicAuthEndpoints = [
  "/api/v1/auth/login",
  "/api/v1/auth/verify-mfa",
  "/api/v1/auth/verify-mfa-recovery",
  "/api/v1/auth/refresh",
];

const isPublicAuthRequest = (url = "") =>
  publicAuthEndpoints.some((endpoint) =>
    url.includes(endpoint)
  );

// Request interceptor: attach the current access token.
axiosInstance.interceptors.request.use(
  (config) => {
    const session = getAuthSession();

    if (session?.accessToken) {
      config.headers.Authorization =
        `${session.tokenType || "Bearer"} ${session.accessToken}`;
    } else {
      delete config.headers.Authorization;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor: refresh and retry once after a 401.
axiosInstance.interceptors.response.use(
  (response) => response,

  async (error: unknown) => {
    if (!axios.isAxiosError(error)) {
      return Promise.reject(error);
    }

    const originalRequest = error.config as RetryConfig | undefined;

    if (
      error.response?.status !== 401 ||
      !originalRequest ||
      originalRequest._retry ||
      isPublicAuthRequest(originalRequest.url)
    ) {
      return Promise.reject(error);
    }

    const currentSession = getAuthSession();

    // No authenticated session: do not attempt refresh.
    if (!currentSession?.accessToken) {
      return Promise.reject(error);
    }

    // Another request is already refreshing the token.
    if (isRefreshing) {
      return new Promise<string>((resolve, reject) => {
        failedQueue.push({ resolve, reject });
      }).then((newToken) => {
        originalRequest.headers.Authorization = `Bearer ${newToken}`;
        return axiosInstance(originalRequest);
      });
    }

    originalRequest._retry = true;
    isRefreshing = true;

    try {
      // The browser sends the HttpOnly refreshToken cookie.
      const response =
        await refreshClient.post<RefreshTokenResponse>(
          "/api/v1/auth/refresh"
        );

      const { accessToken, tokenType, expiresIn } = response.data;

      if (!accessToken) {
        throw new Error("Refresh API did not return an access token.");
      }

      const updatedSession: LoginSuccessResponse = {
        ...currentSession,
        accessToken,
        tokenType: tokenType || "Bearer",
        expiresIn,
      };

      // Save the renewed access token while preserving user details.
      saveAuthSession(updatedSession);

      // Notify AuthContext that the stored session has changed.
      window.dispatchEvent(new Event("auth:session-updated"));

      // Release all requests waiting for the refresh.
      processQueue(null, accessToken);

      // Retry the original request with the new token.
      originalRequest.headers.Authorization =
        `${tokenType || "Bearer"} ${accessToken}`;

      return axiosInstance(originalRequest);

    } catch (refreshError) {
      processQueue(refreshError, null);

      clearAuthSession();

      window.dispatchEvent(new Event("auth:session-expired"));

      return Promise.reject(refreshError);

    } finally {
      isRefreshing = false;
    }
  }
);

export default axiosInstance;
