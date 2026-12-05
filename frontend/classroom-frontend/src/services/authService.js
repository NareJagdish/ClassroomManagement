import api from "./api";

export const loginUser = (credentials) => {
  return api.post("/api/auth/login", credentials);
};