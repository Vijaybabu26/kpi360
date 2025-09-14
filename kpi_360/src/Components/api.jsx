// src/utils/api.js
import axios from "axios";
import { baseUrl, refreshApi } from "./StringConstants/CommonScript";

const api = axios.create({
  baseURL: baseUrl,
});

// Request interceptor → attach access token
api.interceptors.request.use(
  (config) => {
    const token = sessionStorage.getItem("accessToken");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor → refresh if 401
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const refreshToken = sessionStorage.getItem("refreshToken");
        const deviceInfo = navigator.userAgent || "Chrome/120.0.0.0";

        // Call refresh API
        const res = await axios.post(`${baseUrl}${refreshApi}`, {
          refreshToken,
          deviceInfo,
        });

        const newAccessToken = res.data.accessToken;
        const newRefreshToken = res.data.refreshToken;

        // Update tokens in storage
        sessionStorage.setItem("accessToken", newAccessToken);
        sessionStorage.setItem("refreshToken", newRefreshToken);

        // Retry original request with new token
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        console.error("Refresh token failed → logging out", refreshError);
        sessionStorage.clear();
        window.location.href = "/"; // force back to login
      }
    }

    return Promise.reject(error);
  }
);

export default api;
