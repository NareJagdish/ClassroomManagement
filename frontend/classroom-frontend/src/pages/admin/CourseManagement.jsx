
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
  getAllCourses,
  updateCourse,
  deleteCourse,
  createCourse,
} from "../../services/dashboardService";

import "./StaffManagement.css";

function CourseManagement() {
  const navigate = useNavigate();

  // ---------------- STATES ----------------

  const [courseList, setCourseList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [searchText, setSearchText] = useState("");
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const [showEditForm, setShowEditForm] = useState(false);
  const [showAddForm, setShowAddForm] = useState(false);

  const [selectedCourse, setSelectedCourse] = useState(null);
  const [saving, setSaving] = useState(false);
  const [actionMessage, setActionMessage] = useState("");

  const [formData, setFormData] = useState({
    courseCode: "",
    courseName: "",
    courseType: "THEORY",
    credits: "",
    status: "ACTIVE",
  });

  const currentUser = JSON.parse(
    localStorage.getItem("user") ||
      sessionStorage.getItem("user") ||
      "{}"
  );

  // ---------------- RESET FORM ----------------

  const resetForm = () => {
    setFormData({
      courseCode: "",
      courseName: "",
      courseType: "THEORY",
      credits: "",
      status: "ACTIVE",
    });
  };

  // ---------------- FETCH COURSES ----------------

  const fetchCourses = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getAllCourses();
      setCourseList(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load courses."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCourses();
  }, []);

  // ---------------- LOGOUT ----------------

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");

    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");

    navigate("/login");
  };

  // ---------------- INPUT CHANGE ----------------

  const handleInputChange = (e) => {
    const { name, value } = e.target;

    setFormData((previousData) => ({
      ...previousData,
      [name]: value,
    }));
  };

  // ---------------- OPEN UPDATE FORM ----------------

  const handleEdit = (course) => {
    setSelectedCourse(course);

    setFormData({
      courseCode: course.courseCode || "",
      courseName: course.courseName || "",
      courseType: course.courseType || "THEORY",
      credits: course.credits ?? "",
      status: course.status || "ACTIVE",
    });

    setShowEditForm(true);
    setActionMessage("");
  };

  // ---------------- CLOSE UPDATE FORM ----------------

  const closeEditForm = () => {
    if (saving) return;

    setShowEditForm(false);
    setSelectedCourse(null);
    resetForm();
  };

  // ---------------- UPDATE COURSE ----------------

  const handleUpdate = async (e) => {
    e.preventDefault();

    if (!selectedCourse) return;

    try {
      setSaving(true);
      setActionMessage("");

      await updateCourse(selectedCourse.courseId, {
        ...formData,
        credits: Number(formData.credits),
      });

      setShowEditForm(false);
      setSelectedCourse(null);
      resetForm();

      setActionMessage("Course updated successfully.");

      await fetchCourses();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to update course."
      );
    } finally {
      setSaving(false);
    }
  };

  // ---------------- OPEN ADD FORM ----------------

  const openAddForm = () => {
    resetForm();
    setActionMessage("");
    setShowAddForm(true);
  };

  // ---------------- CLOSE ADD FORM ----------------

  const closeAddForm = () => {
    if (saving) return;

    setShowAddForm(false);
    resetForm();
  };

  // ---------------- ADD NEW COURSE ----------------

  const handleAddCourse = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setActionMessage("");

      await createCourse({
        ...formData,
        credits: Number(formData.credits),
      });

      setShowAddForm(false);
      resetForm();

      setActionMessage("New course added successfully.");

      await fetchCourses();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to add course. Please check the course details."
      );
    } finally {
      setSaving(false);
    }
  };

  // ---------------- DELETE COURSE ----------------

  const handleDelete = async (course) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${course.courseName}?`
    );

    if (!confirmed) return;

    try {
      setActionMessage("");

      await deleteCourse(course.courseId);

      setActionMessage("Course deleted successfully.");

      await fetchCourses();
    } catch (err) {
      setActionMessage(
        err.response?.data?.message ||
          "Unable to delete course. It may be linked to other records."
      );
    }
  };

  // ---------------- SEARCH COURSES ----------------

  const filteredCourses = courseList.filter((course) => {
    const search = searchText.toLowerCase();

    return (
      course.courseCode?.toLowerCase().includes(search) ||
      course.courseName?.toLowerCase().includes(search) ||
      course.courseType?.toLowerCase().includes(search) ||
      course.status?.toLowerCase().includes(search)
    );
  });

  // ---------------- SIDEBAR MENU ----------------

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

  // ---------------- COMMON COURSE FORM ----------------

  const renderCourseFields = () => (
    <>
      <label className="staff-form-label">
        Course Code
      </label>
      <input
        className="staff-form-input"
        type="text"
        name="courseCode"
        value={formData.courseCode}
        onChange={handleInputChange}
        maxLength={30}
        required
      />

      <label className="staff-form-label">
        Course Name
      </label>
      <input
        className="staff-form-input"
        type="text"
        name="courseName"
        value={formData.courseName}
        onChange={handleInputChange}
        maxLength={150}
        required
      />

      <label className="staff-form-label">
        Course Type
      </label>
      <select
        className="staff-form-input"
        name="courseType"
        value={formData.courseType}
        onChange={handleInputChange}
        required
      >
        <option value="THEORY">THEORY</option>
        <option value="PRACTICAL">PRACTICAL</option>
        <option value="BOTH">BOTH</option>
      </select>

      <label className="staff-form-label">
        Credits
      </label>
      <input
        className="staff-form-input"
        type="number"
        name="credits"
        min="0.1"
        max="99.9"
        step="0.1"
        value={formData.credits}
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

  // ---------------- UI ----------------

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
                item.path === "/courses" ? "active" : ""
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
              Course Management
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

          {/* PAGE HEADING */}

          <div className="staff-page-heading">
            <div>
              <h1>Courses</h1>
              <p>View and manage all available courses.</p>
            </div>

            <div className="course-heading-actions">
              <button
                className="staff-refresh-button"
                onClick={fetchCourses}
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
                Add Course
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

          {/* TOTAL COURSES */}

          <div className="staff-stat-card">
            <BookOpen size={30} color="#2563eb" />

            <div>
              <h2>{courseList.length}</h2>
              <p>Total Courses</p>
            </div>
          </div>

          {/* SEARCH */}

          <div className="staff-search-box">
            <Search size={19} color="#64748b" />

            <input
              type="text"
              placeholder="Search by course code, name, type or status..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              className="staff-search-input"
            />
          </div>

          {/* COURSE TABLE */}

          <div className="staff-table-container">
            {loading ? (
              <p className="staff-center-text">
                Loading courses...
              </p>
            ) : (
              <table className="staff-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Course Code</th>
                    <th>Course Name</th>
                    <th>Course Type</th>
                    <th>Credits</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredCourses.length === 0 ? (
                    <tr>
                      <td colSpan="7" className="staff-center-text">
                        No courses found.
                      </td>
                    </tr>
                  ) : (
                    filteredCourses.map((course, index) => (
                      <tr key={course.courseId}>
                        <td>{index + 1}</td>

                        <td>{course.courseCode}</td>

                        <td>
                          <strong>{course.courseName}</strong>
                        </td>

                        <td>{course.courseType}</td>

                        <td>{course.credits}</td>

                        <td>
                          <span
                            className={`staff-status-badge ${
                              course.status === "ACTIVE"
                                ? "staff-status-active"
                                : "staff-status-inactive"
                            }`}
                          >
                            {course.status}
                          </span>
                        </td>

                        <td className="staff-action-cell">
                          <button
                            className="staff-edit-button"
                            onClick={() => handleEdit(course)}
                          >
                            <Pencil size={14} />
                            Update
                          </button>

                          <button
                            className="staff-delete-button"
                            onClick={() => handleDelete(course)}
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

      {/* UPDATE COURSE MODAL */}

      {showEditForm && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">

            <div className="staff-modal-header">
              <h2>Update Course</h2>

              <button
                className="staff-close-button"
                type="button"
                onClick={closeEditForm}
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={handleUpdate}>
              {renderCourseFields()}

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

      {/* ADD COURSE MODAL */}

      {showAddForm && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">

            <div className="staff-modal-header">
              <h2>Add New Course</h2>

              <button
                className="staff-close-button"
                type="button"
                onClick={closeAddForm}
                disabled={saving}
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={handleAddCourse}>
              {renderCourseFields()}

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
                  {saving ? "Saving..." : "Add Course"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

    </div>
  );
}

export default CourseManagement;
