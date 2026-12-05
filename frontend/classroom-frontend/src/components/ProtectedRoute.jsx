
import { Navigate, Outlet } from "react-router-dom";

function ProtectedRoute({ allowedRoles }) {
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

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/access-denied" replace />;
  }

  return <Outlet />;
}

export default ProtectedRoute;
