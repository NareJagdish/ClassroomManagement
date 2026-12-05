
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  useNavigate
} from "react-router-dom";

// Page imports
import Login from "./pages/auth/Login";
import Registration from "./pages/auth/Registration";
import AdminDashboard from "./pages/admin/AdminDashboard";
import StaffManagement from "./pages/admin/StaffManagement";
import CourseManagement from "./pages/admin/CourseManagement";
import ClassroomManagement from "./pages/admin/ClassroomManagement";
import AcademicYearManagement from "./pages/admin/AcademicYearManagement";
import ProgramManagement from "./pages/admin/ProgramManagement";
import ProgramYearManagement from "./pages/admin/ProgramYearManagement";
import SemesterManagement from "./pages/admin/SemesterManagement";
import ScheduleManagement from "./pages/admin/ScheduleManagement";
import TeacherDashboard from "./pages/teacher/TeacherDashboard";
import AvailabilityDashboard from "./pages/nonTeaching/AvailabilityDashboard";

// Component imports
import ProtectedRoute from "./components/ProtectedRoute";

// Forgot Password Page
function ForgotPassword() {
  return (
    <div className="container py-5">
      <h2>Forgot Password</h2>
      <p>Please contact your system administrator.</p>
    </div>
  );
}

function InactiveAccount() {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  return (
    <main className="container py-5">
      <h1>Account is not active</h1>
      <p>You are signed in, but your account cannot access system operations.</p>
      <p>Please contact an administrator to activate your account.</p>
      <button className="btn btn-primary" onClick={handleLogout}>
        Sign out
      </button>
    </main>
  );
}

function AccessDenied() {
  return (
    <main className="container py-5">
      <h1>Access denied</h1>
      <p>This account does not have access to the selected page.</p>
    </main>
  );
}

// Main Application
function App() {
  return (
    <BrowserRouter>
      <Routes>

        {/* Default route */}
        <Route
          path="/"
          element={<Navigate to="/login" replace />}
        />

        {/* Public routes */}
        <Route
          path="/login"
          element={<Login />}
        />

        <Route
          path="/register"
          element={<Registration />}
        />

        <Route
          path="/forgot-password"
          element={<ForgotPassword />}
        />

        <Route
          path="/inactive"
          element={<InactiveAccount />}
        />

        <Route
          path="/access-denied"
          element={<AccessDenied />}
        />

        <Route element={<ProtectedRoute allowedRoles={["ADMIN"]} />}>
          <Route
            path="/dashboard"
            element={<AdminDashboard />}
          />

          <Route
            path="/staff"
            element={<StaffManagement />}
          />

          <Route
            path="/courses"
            element={<CourseManagement />}
          />

          <Route
            path="/classrooms"
            element={<ClassroomManagement />}
          />

          <Route
            path="/academic-years"
            element={<AcademicYearManagement />}
          />

          <Route
            path="/programs"
            element={<ProgramManagement />}
          />

          <Route
            path="/program-years"
            element={<ProgramYearManagement />}
          />

          <Route
            path="/semesters"
            element={<SemesterManagement />}
          />

          <Route
            path="/timetable"
            element={<ScheduleManagement />}
          />
        </Route>

        <Route element={<ProtectedRoute allowedRoles={["TEACHING"]} />}>
          <Route
            path="/teacher-dashboard"
            element={<TeacherDashboard />}
          />
        </Route>

        <Route element={<ProtectedRoute allowedRoles={["NON_TEACHING"]} />}>
          <Route
            path="/availability"
            element={<AvailabilityDashboard />}
          />
        </Route>

        {/* Invalid routes */}
        <Route
          path="*"
          element={<Navigate to="/login" replace />}
        />

      </Routes>
    </BrowserRouter>
  );
}

export default App;
