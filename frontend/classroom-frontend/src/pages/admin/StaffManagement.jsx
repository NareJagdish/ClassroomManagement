
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import {
  LayoutDashboard,
  Users,
  BookOpen,
  CalendarDays,
  DoorOpen,
  LogOut,
  Search,
  RefreshCw,
  Menu,
  Pencil,
  Trash2,
  Power,
  X,
} from "lucide-react";

import {
  getAllStaff,
  updateStaff,
  updateStaffStatus,
  deleteStaff,
} from "../../services/dashboardService";

import "./StaffManagement.css";

function StaffManagement() {
  const navigate = useNavigate();

  const [staffList, setStaffList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [searchText, setSearchText] = useState("");
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const [showEditForm, setShowEditForm] = useState(false);
  const [selectedStaff, setSelectedStaff] = useState(null);
  const [saving, setSaving] = useState(false);
  const [actionMessage, setActionMessage] = useState("");

  const [formData, setFormData] = useState({
    employeeCode: "",
    staffName: "",
    email: "",
    phone: "",
    departmentId: "",
  });

  const currentUser = JSON.parse(
    localStorage.getItem("user") ||
    sessionStorage.getItem("user") ||
    "{}"
  );

  // Fetch all staff
  const fetchStaff = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getAllStaff();
      setStaffList(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load staff records."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStaff();
  }, []);

  // Logout
  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");

    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");

    navigate("/login");
  };

  // Open update form
  const handleEdit = (staff) => {
    setSelectedStaff(staff);

    setFormData({
      employeeCode: staff.employeeCode || "",
      staffName: staff.staffName || "",
      email: staff.email || "",
      phone: staff.phone || "",
      departmentId: staff.departmentId || "",
    });

    setShowEditForm(true);
    setActionMessage("");
  };

  // Handle form input
  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  // Close update form
  const closeEditForm = () => {
    if (saving) return;

    setShowEditForm(false);
    setSelectedStaff(null);
  };

  // Save updated staff
  const handleUpdate = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setActionMessage("");

      await updateStaff(selectedStaff.staffId, {
        ...formData,
        departmentId: Number(formData.departmentId),
      });

      setShowEditForm(false);
      setSelectedStaff(null);

      setActionMessage(
        "Staff information updated successfully."
      );

      await fetchStaff();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
        "Unable to update staff information."
      );
    } finally {
      setSaving(false);
    }
  };

  // Change staff status
  const handleStatusChange = async (staff) => {
    const newStatus =
      staff.status === "ACTIVE" ? "NON_ACTIVE" : "ACTIVE";

    const confirmed = window.confirm(
      `Are you sure you want to change ${staff.staffName}'s status to ${newStatus}?`
    );

    if (!confirmed) return;

    try {
      setActionMessage("");

      await updateStaffStatus(staff.staffId, newStatus);

      setActionMessage(
        "Staff status updated successfully."
      );

      await fetchStaff();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
        "Unable to change staff status."
      );
    }
  };

  // Delete staff
  const handleDelete = async (staff) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${staff.staffName}? This action cannot be undone.`
    );

    if (!confirmed) return;

    try {
      setActionMessage("");

      await deleteStaff(staff.staffId);

      setActionMessage("Staff deleted successfully.");

      await fetchStaff();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
        "Unable to delete staff. This staff member may be linked to other records."
      );
    }
  };

  // Search staff
  const filteredStaff = staffList.filter((staff) => {
    const search = searchText.toLowerCase();

    return (
      staff.staffName?.toLowerCase().includes(search) ||
      staff.employeeCode?.toLowerCase().includes(search) ||
      staff.email?.toLowerCase().includes(search) ||
      staff.role?.toLowerCase().includes(search)
    );
  });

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
    <div className="staff-container">

      {/* Sidebar */}
      <aside
        className="staff-sidebar"
        style={{
          width: sidebarOpen ? "250px" : "75px",
        }}
      >
        <h2 className="staff-logo">
          {sidebarOpen ? "CLASSROOM" : "CM"}
        </h2>

        <div className="staff-menu">
          {menuItems.map((item) => (
            <div
              key={item.name}
              onClick={() => navigate(item.path)}
              className={`staff-menu-item ${
                item.path === "/staff" ? "active" : ""
              }`}
              title={item.name}
            >
              {item.icon}
              {sidebarOpen && <span>{item.name}</span>}
            </div>
          ))}
        </div>

        <div className="staff-logout" onClick={handleLogout}>
          <LogOut size={19} />
          {sidebarOpen && <span>Logout</span>}
        </div>
      </aside>

      {/* Main Section */}
      <main className="staff-main">

        {/* Header */}
        <header className="staff-header">
          <div className="staff-header-left">
            <button
              className="staff-icon-button"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={22} />
            </button>

            <h2 className="staff-header-title">
              Staff Management
            </h2>
          </div>

          <div className="staff-user-info">
            <div className="staff-avatar">
              {(currentUser.staffName || "A")
                .charAt(0)
                .toUpperCase()}
            </div>

            <div>
              <strong>
                {currentUser.staffName || "Administrator"}
              </strong>

              <div className="staff-role-text">
                {currentUser.role || "ADMIN"}
              </div>
            </div>
          </div>
        </header>

        {/* Page Content */}
        <section className="staff-content">

          <div className="staff-page-heading">
            <div>
              <h1>Staff Members</h1>
              <p>
                Manage staff information and account status.
              </p>
            </div>

            <button
              className="staff-refresh-button"
              onClick={fetchStaff}
              disabled={loading}
            >
              <RefreshCw size={16} />
              Refresh
            </button>
          </div>

          {/* Success Message */}
          {actionMessage && (
            <div className="staff-message">
              {actionMessage}

              <button
                className="staff-message-close"
                onClick={() => setActionMessage("")}
              >
                <X size={16} />
              </button>
            </div>
          )}

          {/* Error Message */}
          {error && (
            <div className="staff-error">
              {error}
            </div>
          )}

          {/* Total Staff */}
          <div className="staff-stat-card">
            <Users size={30} color="#2563eb" />

            <div>
              <h2>{staffList.length}</h2>
              <p>Total Staff Members</p>
            </div>
          </div>

          {/* Search */}
          <div className="staff-search-box">
            <Search size={19} color="#64748b" />

            <input
              type="text"
              placeholder="Search by name, employee code, email or role..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              className="staff-search-input"
            />
          </div>

          {/* Staff Table */}
          <div className="staff-table-container">
            {loading ? (
              <p className="staff-center-text">
                Loading staff records...
              </p>
            ) : (
              <table className="staff-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Employee Code</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredStaff.length === 0 ? (
                    <tr>
                      <td colSpan="8" className="staff-center-text">
                        No staff records found.
                      </td>
                    </tr>
                  ) : (
                    filteredStaff.map((staff, index) => (
                      <tr key={staff.staffId}>
                        <td>{index + 1}</td>

                        <td>{staff.employeeCode}</td>

                        <td>
                          <strong>{staff.staffName}</strong>
                        </td>

                        <td>{staff.email}</td>

                        <td>{staff.phone}</td>

                        <td>{staff.role}</td>

                        <td>
                          <span
                            className={`staff-status-badge ${
                              staff.status === "ACTIVE"
                                ? "staff-status-active"
                                : "staff-status-inactive"
                            }`}
                          >
                            {staff.status}
                          </span>
                        </td>

                        <td className="staff-action-cell">

                          {/* Update */}
                          <button
                            className="staff-edit-button"
                            onClick={() => handleEdit(staff)}
                          >
                            <Pencil size={14} />
                            Update
                          </button>

                          {/* Change Status */}
                          <button
                            className="staff-status-button"
                            onClick={() => handleStatusChange(staff)}
                          >
                            <Power size={14} />

                            {staff.status === "ACTIVE"
                              ? "Deactivate"
                              : "Activate"}
                          </button>

                          {/* Delete */}
                          <button
                            className="staff-delete-button"
                            onClick={() => handleDelete(staff)}
                          >
                            <Trash2 size={14} />
                            Delete
                          </button>

                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            )}
          </div>
        </section>
      </main>

      {/* Update Staff Modal */}
      
      {/* Update Staff Modal */}
      {showEditForm && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">

            <div className="staff-modal-header">
              <h2>Update Staff Information</h2>

              <button
                className="staff-close-button"
                onClick={closeEditForm}
                type="button"
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={handleUpdate}>

              {/* Employee Code - Disabled */}
              <label className="staff-form-label">
                Employee Code
              </label>

              <input
                type="text"
                className="staff-form-input"
                name="employeeCode"
                value={formData.employeeCode}
                disabled
              />

              {/* Staff Name */}
              <label className="staff-form-label">
                Staff Name
              </label>

              <input
                className="staff-form-input"
                name="staffName"
                value={formData.staffName}
                onChange={handleInputChange}
                required
              />

              {/* Email */}
              <label className="staff-form-label">
                Email
              </label>

              <input
                className="staff-form-input"
                type="email"
                name="email"
                value={formData.email}
                onChange={handleInputChange}
                required
              />

              {/* Phone */}
              <label className="staff-form-label">
                Phone
              </label>

              <input
                className="staff-form-input"
                name="phone"
                value={formData.phone}
                onChange={handleInputChange}
                required
              />

              {/* Department ID */}
              <label className="staff-form-label">
                Department ID
              </label>

              <input
                className="staff-form-input"
                type="number"
                min="1"
                name="departmentId"
                value={formData.departmentId}
                onChange={handleInputChange}
                required
              />

              {/* Form Buttons */}
              <div className="staff-modal-actions">

                <button
                  type="button"
                  className="staff-cancel-button"
                  onClick={closeEditForm}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="staff-save-button"
                  disabled={saving}
                >
                  {saving ? "Saving..." : "Save Changes"}
                </button>

              </div>
            </form>
          </div>
        </div>
      )}

    </div>
  );
}

export default StaffManagement;
