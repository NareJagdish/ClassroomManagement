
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
  X,
  Plus,
} from "lucide-react";

import {
  getAllClassrooms,
  createClassroom,
  updateClassroom,
  deleteClassroom,
} from "../../services/dashboardService";

import "./StaffManagement.css";

function ClassroomManagement() {
  const navigate = useNavigate();

  const [classroomList, setClassroomList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [searchText, setSearchText] = useState("");
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const [showAddForm, setShowAddForm] = useState(false);
  const [showEditForm, setShowEditForm] = useState(false);

  const [selectedClassroom, setSelectedClassroom] = useState(null);
  const [saving, setSaving] = useState(false);
  const [actionMessage, setActionMessage] = useState("");

  const [formData, setFormData] = useState({
    roomNo: "",
    buildingName: "",
    floorNo: "",
    capacity: "",
    status: "ACTIVE",
  });

  const currentUser = JSON.parse(
    localStorage.getItem("user") ||
      sessionStorage.getItem("user") ||
      "{}"
  );

  // Reset form
  const resetForm = () => {
    setFormData({
      roomNo: "",
      buildingName: "",
      floorNo: "",
      capacity: "",
      status: "ACTIVE",
    });
  };

  // Fetch classrooms
  const fetchClassrooms = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getAllClassrooms();
      setClassroomList(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load classrooms."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchClassrooms();
  }, []);

  // Logout
  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");

    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");

    navigate("/login");
  };

  // Handle input changes
  const handleInputChange = (e) => {
    const { name, value } = e.target;

    setFormData((previousData) => ({
      ...previousData,
      [name]: value,
    }));
  };

  // Open Add Form
  const openAddForm = () => {
    resetForm();
    setActionMessage("");
    setShowAddForm(true);
  };

  // Close Add Form
  const closeAddForm = () => {
    if (saving) return;

    setShowAddForm(false);
    resetForm();
  };

  // Add Classroom
  const handleAddClassroom = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setActionMessage("");

      await createClassroom({
        ...formData,
        floorNo: Number(formData.floorNo),
        capacity: Number(formData.capacity),
      });

      setShowAddForm(false);
      resetForm();

      setActionMessage("Classroom added successfully.");

      await fetchClassrooms();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to add classroom. Please check the details."
      );
    } finally {
      setSaving(false);
    }
  };

  // Open Edit Form
  const handleEdit = (classroom) => {
    setSelectedClassroom(classroom);

    setFormData({
      roomNo: classroom.roomNo || "",
      buildingName: classroom.buildingName || "",
      floorNo: classroom.floorNo ?? "",
      capacity: classroom.capacity ?? "",
      status: classroom.status || "ACTIVE",
    });

    setActionMessage("");
    setShowEditForm(true);
  };

  // Close Edit Form
  const closeEditForm = () => {
    if (saving) return;

    setShowEditForm(false);
    setSelectedClassroom(null);
    resetForm();
  };

  // Update Classroom
  const handleUpdate = async (e) => {
    e.preventDefault();

    if (!selectedClassroom) return;

    try {
      setSaving(true);
      setActionMessage("");

      await updateClassroom(
        selectedClassroom.classroomId,
        {
          ...formData,
          floorNo: Number(formData.floorNo),
          capacity: Number(formData.capacity),
        }
      );

      setShowEditForm(false);
      setSelectedClassroom(null);
      resetForm();

      setActionMessage("Classroom updated successfully.");

      await fetchClassrooms();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to update classroom."
      );
    } finally {
      setSaving(false);
    }
  };

  // Delete Classroom
  const handleDelete = async (classroom) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete classroom ${classroom.roomNo}?`
    );

    if (!confirmed) return;

    try {
      setActionMessage("");

      await deleteClassroom(classroom.classroomId);

      setActionMessage("Classroom deleted successfully.");

      await fetchClassrooms();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to delete classroom. It may be linked to other records."
      );
    }
  };

  // Search Classrooms
  const filteredClassrooms = classroomList.filter((classroom) => {
    const search = searchText.toLowerCase();

    return (
      classroom.roomNo?.toLowerCase().includes(search) ||
      classroom.buildingName?.toLowerCase().includes(search) ||
      classroom.status?.toLowerCase().includes(search) ||
      String(classroom.floorNo).includes(search) ||
      String(classroom.capacity).includes(search)
    );
  });

  // Sidebar Menu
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

  // Common Form Fields
  const renderClassroomFields = () => (
    <>
      <label className="staff-form-label">
        Room Number
      </label>
      <input
        className="staff-form-input"
        type="text"
        name="roomNo"
        value={formData.roomNo}
        onChange={handleInputChange}
        maxLength={30}
        required
      />

      <label className="staff-form-label">
        Building Name
      </label>
      <input
        className="staff-form-input"
        type="text"
        name="buildingName"
        value={formData.buildingName}
        onChange={handleInputChange}
        maxLength={100}
        required
      />

      <label className="staff-form-label">
        Floor Number
      </label>
      <input
        className="staff-form-input"
        type="number"
        name="floorNo"
        min="0"
        step="1"
        value={formData.floorNo}
        onChange={handleInputChange}
        required
      />

      <label className="staff-form-label">
        Capacity
      </label>
      <input
        className="staff-form-input"
        type="number"
        name="capacity"
        min="1"
        step="1"
        value={formData.capacity}
        onChange={handleInputChange}
        required
      />

      <label className="staff-form-label">
        Status
      </label>
      <select
        className="staff-form-input"
        name="status"
        value={formData.status}
        onChange={handleInputChange}
        required
      >
        <option value="ACTIVE">ACTIVE</option>
        <option value="NON_ACTIVE">NON_ACTIVE</option>
      </select>
    </>
  );

  return (
    <div className="staff-container">

      {/* SIDEBAR */}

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
                item.path === "/classrooms" ? "active" : ""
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

      {/* MAIN SECTION */}

      <main className="staff-main">

        {/* HEADER */}

        <header className="staff-header">
          <div className="staff-header-left">
            <button
              className="staff-icon-button"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={22} />
            </button>

            <h2 className="staff-header-title">
              Classroom Management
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

        {/* PAGE CONTENT */}

        <section className="staff-content">

          <div className="staff-page-heading">
            <div>
              <h1>Classrooms</h1>
              <p>
                View and manage all available classrooms.
              </p>
            </div>

            <div className="course-heading-actions">
              <button
                className="staff-refresh-button"
                onClick={fetchClassrooms}
                disabled={loading}
              >
                <RefreshCw size={16} />
                Refresh
              </button>

              <button
                className="staff-save-button"
                onClick={openAddForm}
              >
                <Plus size={16} />
                Add Classroom
              </button>
            </div>
          </div>

          {/* MESSAGES */}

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

          {error && (
            <div className="staff-error">
              {error}
            </div>
          )}

          {/* TOTAL CLASSROOMS */}

          <div className="staff-stat-card">
            <DoorOpen size={30} color="#2563eb" />

            <div>
              <h2>{classroomList.length}</h2>
              <p>Total Classrooms</p>
            </div>
          </div>

          {/* SEARCH */}

          <div className="staff-search-box">
            <Search size={19} color="#64748b" />

            <input
              type="text"
              placeholder="Search by room, building, floor, capacity or status..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              className="staff-search-input"
            />
          </div>

          {/* CLASSROOM TABLE */}

          <div className="staff-table-container">
            {loading ? (
              <p className="staff-center-text">
                Loading classrooms...
              </p>
            ) : (
              <table className="staff-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Room Number</th>
                    <th>Building Name</th>
                    <th>Floor</th>
                    <th>Capacity</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredClassrooms.length === 0 ? (
                    <tr>
                      <td colSpan="7" className="staff-center-text">
                        No classrooms found.
                      </td>
                    </tr>
                  ) : (
                    filteredClassrooms.map((classroom, index) => (
                      <tr key={classroom.classroomId}>
                        <td>{index + 1}</td>

                        <td>
                          <strong>{classroom.roomNo}</strong>
                        </td>

                        <td>{classroom.buildingName}</td>

                        <td>{classroom.floorNo}</td>

                        <td>{classroom.capacity}</td>

                        <td>
                          <span
                            className={`staff-status-badge ${
                              classroom.status === "ACTIVE"
                                ? "staff-status-active"
                                : "staff-status-inactive"
                            }`}
                          >
                            {classroom.status}
                          </span>
                        </td>

                        <td className="staff-action-cell">
                          <button
                            className="staff-edit-button"
                            onClick={() => handleEdit(classroom)}
                          >
                            <Pencil size={14} />
                            Update
                          </button>

                          <button
                            className="staff-delete-button"
                            onClick={() => handleDelete(classroom)}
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

      {/* ADD CLASSROOM MODAL */}

      {showAddForm && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">

            <div className="staff-modal-header">
              <h2>Add New Classroom</h2>

              <button
                className="staff-close-button"
                type="button"
                onClick={closeAddForm}
                disabled={saving}
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={handleAddClassroom}>
              {renderClassroomFields()}

              <div className="staff-modal-actions">
                <button
                  type="button"
                  className="staff-cancel-button"
                  onClick={closeAddForm}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="staff-save-button"
                  disabled={saving}
                >
                  {saving ? "Saving..." : "Add Classroom"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* UPDATE CLASSROOM MODAL */}

      {showEditForm && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">

            <div className="staff-modal-header">
              <h2>Update Classroom</h2>

              <button
                className="staff-close-button"
                type="button"
                onClick={closeEditForm}
                disabled={saving}
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={handleUpdate}>
              {renderClassroomFields()}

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

export default ClassroomManagement;
