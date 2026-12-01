// import {
//   createContext,
//   useCallback,
//   useEffect,
//   useMemo,
//   useState,
// } from "react";

// import type { ReactNode } from "react";
// import { useNavigate } from "react-router-dom";
// import axios from "axios";
// import axiosInstance from "../services/api/axiosInstance";
// import type {
//   LoginSuccessResponse,
// } from "../features/auth/types/auth.types";
// import {
//   saveAuthSession,
//   getAuthSession,
//   clearAuthSession,
// } from "../utils/storage";
// import { refreshTokenApi } from "../features/auth/api/authApi";

// interface AuthContextType {
//   auth: LoginSuccessResponse | null;
//   isAuthenticated: boolean;
//   login: (data: LoginSuccessResponse) => void;
//   logout: () => void;
//   refreshAccessToken: () => Promise<string>;
// }

// export const AuthContext = createContext<AuthContextType | undefined>(
//   undefined
// );

// interface AuthProviderProps {
//   children: ReactNode;
// }

// export function AuthProvider({ children }: AuthProviderProps) {
//   const navigate = useNavigate();

//   // Restore existing authenticated session on application startup.
//   const [auth, setAuth] = useState<LoginSuccessResponse | null>(
//     () => getAuthSession()
//   );

//   // Establish authenticated session after successful login or MFA.
//   const login = useCallback((data: LoginSuccessResponse) => {
//     if (!data?.accessToken) {
//       throw new Error("Valid authentication token is required.");
//     }

//     saveAuthSession(data);
//     setAuth(data);
//   }, []);

//   const refreshAccessToken = useCallback(async (): Promise<string> => {
//   try {
//     const currentSession = getAuthSession();

//     if (!currentSession) {
//       throw new Error("No authenticated session found.");
//     }

//     const response = await refreshTokenApi();

//     if (!response.accessToken) {
//       throw new Error("New access token was not received.");
//     }

//     const updatedSession: LoginSuccessResponse = {
//       ...currentSession,
//       accessToken: response.accessToken,
//       tokenType: response.tokenType || "Bearer",
//       expiresIn: response.expiresIn,
//     };

//     saveAuthSession(updatedSession);
//     setAuth(updatedSession);

//     return response.accessToken;

//   } catch (error) {
//     clearAuthSession();
//     setAuth(null);

//     navigate("/login", { replace: true });

//     throw error;
//   }
// }, [navigate]);

//   // Clear authenticated session.
//   const logout = useCallback(() => {
//     clearAuthSession();
//     setAuth(null);

//     navigate("/login", { replace: true });
//   }, [navigate]);

//   // Configure Axios interceptors.
//   useEffect(() => {
//     // Request interceptor.
//     const requestInterceptor = axiosInstance.interceptors.request.use((config) => {
//       const session = getAuthSession();
      
//       if (session && "accessToken" in session && session.accessToken) {
//         config.headers.Authorization = `${session.tokenType} ${session.accessToken}`;
//       }

//       return config;
//     });

//     // Response interceptor.
//     const responseInterceptor =
//       axiosInstance.interceptors.response.use(
//         (response) => response,

//         (error: unknown) => {
//           if (
//             axios.isAxiosError(error) &&
//             error.response?.status === 401
//           ) {
//             const requestUrl = error.config?.url ?? "";

//             // Public authentication endpoints should not trigger logout.
//             const publicAuthEndpoints = [
//               "/api/v1/auth/login",
//               "/api/v1/auth/verify-mfa",
//             ];

//             const isPublicAuthRequest = publicAuthEndpoints.some(
//               (endpoint) => requestUrl.includes(endpoint)
//             );

//             if (!isPublicAuthRequest && getAuthSession()) {
//               logout();
//             }
//           }

//           return Promise.reject(error);
//         }
//       );

//     // Remove interceptors when provider unmounts.
//     return () => {
//       axiosInstance.interceptors.request.eject(
//         requestInterceptor
//       );

//       axiosInstance.interceptors.response.eject(
//         responseInterceptor
//       );
//     };
//   }, [logout]);

//   // Context value.
//   const value = useMemo<AuthContextType>(
//     () => ({
//       auth,
//       isAuthenticated: Boolean(auth?.accessToken),
//       login,
//       logout,
//       refreshAccessToken
//     }),
//     [auth, login, logout,refreshAccessToken]
//   );

//   return (
//     <AuthContext.Provider value={value}>
//       {children}
//     </AuthContext.Provider>
//   );
// }


import {
  createContext,
  useCallback,
  useEffect,
  useMemo,
  useState,
} from "react";

import type { ReactNode } from "react";

import { useNavigate } from "react-router-dom";

import type {
  LoginSuccessResponse,
} from "../features/auth/types/auth.types";
import { refreshTokenApi } from "../features/auth/api/authApi";
import axiosInstance from "../services/api/axiosInstance";
import {
  saveAuthSession,
  getAuthSession,
  clearAuthSession,
} from "../utils/storage";

interface AuthContextType {
  auth: LoginSuccessResponse | null;
  isAuthenticated: boolean;
  login: (data: LoginSuccessResponse) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(
  undefined
);

interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  const navigate = useNavigate();

  // Restore authenticated session when application starts.
  const [auth, setAuth] = useState<LoginSuccessResponse | null>(
    () => getAuthSession()
  );

  // Establish authenticated session after login or MFA verification.
  const login = useCallback((data: LoginSuccessResponse) => {
    if (!data?.accessToken) {
      throw new Error("Valid authentication token is required.");
    }

    saveAuthSession(data);
    setAuth(data);
  }, []);

  // Clear authenticated session and return to login.
  const logout = useCallback(() => {
    clearAuthSession();
    setAuth(null);

    navigate("/login", { replace: true });
  }, [navigate]);


  // Automatically refresh the access token before expiry.
useEffect(() => {
  if (!auth?.accessToken || !auth.expiresIn) {
    return;
  }

  // Login response previously used milliseconds (900000),
  // while refresh response uses seconds (900).
  const expiresInMs =
    auth.expiresIn > 10000
      ? auth.expiresIn
      : auth.expiresIn * 1000;

  // Refresh 60 seconds before expiry.
  const refreshDelay = Math.max(
    expiresInMs - 60_000,
    5_000
  );

  const timer = window.setTimeout(async () => {
    try {
      const response = await refreshTokenApi();

      if (!response.accessToken) {
        throw new Error("Access token was not returned.");
      }

      const currentSession = getAuthSession();

      if (!currentSession) {
        return;
      }

      const updatedSession: LoginSuccessResponse = {
        ...currentSession,
        accessToken: response.accessToken,
        tokenType: response.tokenType || "Bearer",
        expiresIn: response.expiresIn,
      };

      saveAuthSession(updatedSession);

      // Update React authentication state.
      window.dispatchEvent(
        new Event("auth:session-updated")
      );

    } catch {
      clearAuthSession();

      window.dispatchEvent(
        new Event("auth:session-expired")
      );
    }
  }, refreshDelay);

  return () => {
    window.clearTimeout(timer);
  };
}, [auth]);

  // Listen for session changes made by the Axios interceptor.
  useEffect(() => {
    const handleSessionUpdated = () => {
      setAuth(getAuthSession());
    };

    const handleSessionExpired = () => {
      clearAuthSession();
      setAuth(null);

      navigate("/login", { replace: true });
    };

    window.addEventListener(
      "auth:session-updated",
      handleSessionUpdated
    );

    window.addEventListener(
      "auth:session-expired",
      handleSessionExpired
    );

    return () => {
      window.removeEventListener(
        "auth:session-updated",
        handleSessionUpdated
      );

      window.removeEventListener(
        "auth:session-expired",
        handleSessionExpired
      );
    };
  }, [navigate]);

  const value = useMemo<AuthContextType>(
    () => ({
      auth,
      isAuthenticated: Boolean(auth?.accessToken),
      login,
      logout,
    }),
    [auth, login, logout]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}
