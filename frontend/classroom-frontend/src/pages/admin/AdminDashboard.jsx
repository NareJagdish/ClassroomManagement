
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import {
  LayoutDashboard,
  Users,
  BookOpen,
  School,
  CalendarDays,
  DoorOpen,
  LogOut,
  Menu,
  RefreshCw,
} from "lucide-react";

import {
  getAllStaff,
  getAllCourses,
  getAllClassrooms,
} from "../../services/dashboardService";

import "./AdminDashboard.css";

function AdminDashboard() {
  const navigate = useNavigate();

  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [staffCount, setStaffCount] = useState(0);
  const [courseCount, setCourseCount] = useState(0);
  const [classroomCount, setClassroomCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [timetableCount, setTimetableCount] = useState(0);

  const currentUser = JSON.parse(
    localStorage.getItem("user") ||
    sessionStorage.getItem("user") ||
    "{}"
  );

  // Fetch dashboard statistics
  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      setError("");

      const [staffResponse, courseResponse, classroomResponse] =
        await Promise.all([
          getAllStaff(),
          getAllCourses(),
          getAllClassrooms(),
        ]);

      setStaffCount(staffResponse.data.length);
      setCourseCount(courseResponse.data.length);
      setClassroomCount(classroomResponse.data.length);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load dashboard information."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
  }, []);

  // Logout
  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");

    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");

    navigate("/login");
  };

  // Sidebar menu
  const menuItems = [
    {
      name: "Dashboard",
      icon: <LayoutDashboard size={19} />,
      path: "/dashboard",
    },
    {
      name: "Staff Management",
      icon: <Users size={19} />,
      path: "/staff",
    },
    {
      name: "Courses",
      icon: <BookOpen size={19} />,
      path: "/courses",
    },
    {
      name: "Programs",
      icon: <School size={19} />,
      path: "/programs",
    },
    {
      name: "Program Years",
      icon: <CalendarDays size={19} />,
      path: "/program-years",
    },
    {
      name: "Semesters",
      icon: <CalendarDays size={19} />,
      path: "/semesters",
    },
    {
      name: "Timetable",
      icon: <CalendarDays size={19} />,
      path: "/timetable",
    },
    {
      name: "Classrooms",
      icon: <DoorOpen size={19} />,
      path: "/classrooms",
    },
  ];

  return (
    <div className="admin-dashboard-container">

      {/* Sidebar */}
      <aside
        className="admin-sidebar"
        style={{
          width: sidebarOpen ? "250px" : "75px",
        }}
      >
        <h2 className="admin-logo">
          {sidebarOpen ? "CLASSROOM" : "CM"}
        </h2>

        <div className="admin-menu">
          {menuItems.map((item) => (
            <div
              key={item.name}
              onClick={() => navigate(item.path)}
              className={`admin-menu-item ${
                item.path === "/dashboard" ? "active" : ""
              }`}
              title={item.name}
            >
              {item.icon}
              {sidebarOpen && <span>{item.name}</span>}
            </div>
          ))}
        </div>

        <div className="admin-logout" onClick={handleLogout}>
          <LogOut size={19} />
          {sidebarOpen && <span>Logout</span>}
        </div>
      </aside>

      {/* Main Section */}
      <main className="admin-dashboard-main">

        {/* Header */}
        <header className="admin-header">
          <div className="admin-header-left">

            <button
              className="admin-icon-button"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={22} />
            </button>

            <h2 className="admin-header-title">
              Admin Dashboard
            </h2>

          </div>

          <div className="admin-user-info">

            <div className="admin-avatar">
              {(currentUser.staffName || "A")
                .charAt(0)
                .toUpperCase()}
            </div>

            <div>
              <strong>
                {currentUser.staffName || "Administrator"}
              </strong>

              <div className="admin-role-text">
                {currentUser.role || "ADMIN"}
              </div>
            </div>

          </div>
        </header>

        {/* Dashboard Content */}
        <section className="admin-dashboard-content">

          <div className="admin-page-heading">
            <div>
               <h1>Welcome, {currentUser.staffName || "Admin"}!</h1>
            </div>

            <button
              className="admin-refresh-button"
              onClick={fetchDashboardData}
              disabled={loading}
            >
              <RefreshCw size={16} />
              Refresh
            </button>
          </div>

          {error && (
            <div className="admin-error">
              {error}
            </div>
          )}

          {/* Statistics Cards */}
          <div className="admin-stats-grid">

            {/* Total Staff */}
            <div
              className="admin-stat-card clickable"
              onClick={() => navigate("/staff")}
            >
              <div className="admin-stat-icon staff-icon">
                <Users size={27} />
              </div>

              <div>
                <p>Total Staff</p>
                <h2>
                  {loading ? "..." : staffCount}
                </h2>
                <span>View all staff members</span>
              </div>
            </div>

            {/* Total Courses */}
            <div 
              className="admin-stat-card clickable"
              onClick={() => navigate("/courses")}
            >
              <div className="admin-stat-icon course-icon">
                <BookOpen size={27} />
              </div>

              <div>
                <p>Total Courses</p>
                <h2>
                  {loading ? "..." : courseCount}
                </h2>
                <span>Registered courses</span>
              </div>
            </div>

            {/* Total Classrooms */}
            <div className="admin-stat-card">
              <div className="admin-stat-icon classroom-icon">
                <DoorOpen size={27} />
              </div>

              <div>
                <p>Total Classrooms</p>
                <h2>
                  {loading ? "..." : classroomCount}
                </h2>
                <span>Available classrooms</span>
              </div>
            </div>

            {/* Total TimeTables */}
            {/*
            <div className="admin-stat-card">
              <div className="admin-stat-icon classroom-icon">
                <DoorOpen size={27} />
              </div>

              <div>
                <p>Total TimeTables</p>
                <h2>
                  {loading ? "..." : timetableCount}
                </h2>
                <span>Available time tables</span>
              </div>
            </div>*/}
          </div>



          {/* Recent Activity */}
          {/*
          <div className="admin-recent-section">
            <h2>Quick Information</h2>

            <div className="admin-information-card">
              <h3>Welcome, {currentUser.staffName || "Admin"}!</h3>
              <p>
                Use the sidebar to manage staff, courses,
                classrooms and timetables.
              </p>
            </div>
          </div>*/}

        </section>
      </main>
    </div>
  );
}

export default AdminDashboard;
