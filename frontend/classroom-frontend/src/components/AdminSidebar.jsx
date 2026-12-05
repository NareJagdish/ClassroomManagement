import { NavLink, useNavigate } from "react-router-dom";
import {
  BookOpen,
  CalendarDays,
  DoorOpen,
  LayoutDashboard,
  LogOut,
  School,
  Users,
} from "lucide-react";

import "./AdminSidebar.css";

const links = [
  { label: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
  { label: "Staff Management", path: "/staff", icon: Users },
  { label: "Subjects", path: "/courses", icon: BookOpen },
  { label: "Streams", path: "/programs", icon: School },
  { label: "Study Years", path: "/program-years", icon: CalendarDays },
  { label: "Semesters", path: "/semesters", icon: CalendarDays },
  { label: "Timetable", path: "/timetable", icon: CalendarDays },
  { label: "Classrooms", path: "/classrooms", icon: DoorOpen },
  { label: "Academic Years (dates)", path: "/academic-years", icon: CalendarDays },
];

function AdminSidebar() {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  return (
    <aside className="admin-navigation-sidebar">
      <h2 className="admin-navigation-logo">CLASSROOM</h2>
      <nav className="admin-navigation-menu" aria-label="Admin navigation">
        {links.map(({ label, path, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            className={({ isActive }) => (
              `admin-navigation-link${isActive ? " active" : ""}`
            )}
          >
            <Icon size={19} />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>
      <button
        type="button"
        className="admin-navigation-logout"
        onClick={handleLogout}
      >
        <LogOut size={19} />
        <span>Sign out</span>
      </button>
    </aside>
  );
}

export default AdminSidebar;
