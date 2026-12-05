
import { Navigate, Outlet } from "react-router-dom";

function ProtectedRoute() {
  const token =
    localStorage.getItem("authToken") ||
    sessionStorage.getItem("authToken");
  const user = JSON.parse(
    localStorage.getItem("user") ||
    sessionStorage.getItem("user") ||
    "{}"
  );

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  if (user.status !== "ACTIVE") {
    return <Navigate to="/inactive" replace />;
  }

  return <Outlet />;
}

export default ProtectedRoute;
