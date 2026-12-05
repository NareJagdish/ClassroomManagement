import api from "./api";

export const loginUser = (credentials) => {
  return api.post("/api/auth/login", credentials);
};

export const registerStaff = (registration) => {
  return api.post("/api/auth/register", registration);
};

export const getRegistrationDepartments = () => {
  return api.get("/api/departments");
};