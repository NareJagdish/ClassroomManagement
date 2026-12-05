
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  BookOpen,
  School,
  CalendarDays,
  Search,
  RefreshCw,
  Plus,
  Pencil,
  Trash2,
  LogOut,
  X,
} from "lucide-react";

import {
  getAllAcademicYears,
  createAcademicYear,
  updateAcademicYear,
  deleteAcademicYear,
} from "../../services/dashboardService";

import "./StaffManagement.css";

function AcademicYearManagement() {
  const navigate = useNavigate();

  const [academicYears, setAcademicYears] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchText, setSearchText] = useState("");
  const [showAddForm, setShowAddForm] = useState(false);
  const [showEditForm, setShowEditForm] = useState(false);
  const [selectedAcademicYear, setSelectedAcademicYear] = useState(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [actionMessage, setActionMessage] = useState("");

  const emptyForm = {
    academicYear: "",
    startDate: "",
    endDate: "",
    status: "ACTIVE",
  };

  const [formData, setFormData] = useState(emptyForm);

  const fetchAcademicYears = async () => {
    setLoading(true);
    setError("");

    try {
      const response = await getAllAcademicYears();
      setAcademicYears(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Failed to load academic years."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAcademicYears();
  }, []);

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login");
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const openAddForm = () => {
    setFormData(emptyForm);
    setError("");
    setShowAddForm(true);
  };

  const openEditForm = (academicYear) => {
    setSelectedAcademicYear(academicYear);

    setFormData({
      academicYear: academicYear.academicYear || "",
      startDate: academicYear.startDate || "",
      endDate: academicYear.endDate || "",
      status: academicYear.status || "ACTIVE",
    });

    setError("");
    setShowEditForm(true);
  };

  const closeForms = () => {
    setShowAddForm(false);
    setShowEditForm(false);
    setSelectedAcademicYear(null);
    setError("");
  };

  const validateForm = () => {
    if (
      !formData.academicYear.trim() ||
      !formData.startDate ||
      !formData.endDate
    ) {
      setError("Please fill in all required fields.");
      return false;
    }

    if (formData.startDate >= formData.endDate) {
      setError("End date must be after start date.");
      return false;
    }

    return true;
  };

  const handleAddAcademicYear = async (e) => {
    e.preventDefault();
    setError("");

    if (!validateForm()) return;

    setSaving(true);

    try {
      await createAcademicYear({
        ...formData,
        academicYear: formData.academicYear.trim(),
      });

      closeForms();
      setActionMessage("Academic year added successfully.");
      await fetchAcademicYears();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Failed to add academic year. Check if it already exists."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleUpdateAcademicYear = async (e) => {
    e.preventDefault();
    setError("");

    if (!validateForm()) return;

    setSaving(true);

    try {
      await updateAcademicYear(
        selectedAcademicYear.academicYearId,
        {
          ...formData,
          academicYear: formData.academicYear.trim(),
        }
      );

      closeForms();
      setActionMessage("Academic year updated successfully.");
      await fetchAcademicYears();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Failed to update academic year."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteAcademicYear = async (academicYear) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete academic year ${academicYear.academicYear}?`
    );

    if (!confirmed) return;

    setError("");
    setActionMessage("");

    try {
      await deleteAcademicYear(academicYear.academicYearId);
      setActionMessage("Academic year deleted successfully.");
      await fetchAcademicYears();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Failed to delete academic year."
      );
    }
  };

  const filteredAcademicYears = academicYears.filter((item) => {
    const search = searchText.toLowerCase();

    return (
      item.academicYear?.toLowerCase().includes(search) ||
      item.status?.toLowerCase().includes(search)
    );
  });

  const renderAcademicYearFields = () => (
    <>
      <div className="mb-3">
        <label className="staff-form-label">
          Academic Year *
        </label>
        <input
          type="text"
          name="academicYear"
          className="staff-form-input"
          placeholder="Example: 2026-2027"
          maxLength={9}
          value={formData.academicYear}
          onChange={handleInputChange}
          required
        />
      </div>

      <div className="mb-3">
        <label className="staff-form-label">
          Start Date *
        </label>
        <input
          type="date"
          name="startDate"
          className="staff-form-input"
          value={formData.startDate}
          onChange={handleInputChange}
          required
        />
      </div>

      <div className="mb-3">
        <label className="staff-form-label">
          End Date *
        </label>
        <input
          type="date"
          name="endDate"
          className="staff-form-input"
          value={formData.endDate}
          onChange={handleInputChange}
          required
        />
      </div>

      <div className="mb-3">
        <label className="staff-form-label">
          Status *
        </label>
        <select
          name="status"
          className="staff-form-input"
          value={formData.status}
          onChange={handleInputChange}
          required
        >
          <option value="ACTIVE">ACTIVE</option>
          <option value="NON_ACTIVE">NON_ACTIVE</option>
        </select>
      </div>
    </>
  );

  return (
    <div className="staff-container">
      <aside className="staff-sidebar">
        <div className="staff-logo">
          <School size={25} />
          <span>Classroom</span>
        </div>

        <nav className="staff-menu">
          <div
            className="staff-menu-item"
            onClick={() => navigate("/dashboard")}
          >
            <LayoutDashboard size={18} />
            Dashboard
          </div>

          <div
            className="staff-menu-item"
            onClick={() => navigate("/staff")}
          >
            <Users size={18} />
            Staff Management
          </div>

          <div
            className="staff-menu-item"
            onClick={() => navigate("/courses")}
          >
            <BookOpen size={18} />
            Courses
          </div>

          <div
            className="staff-menu-item"
            onClick={() => navigate("/classrooms")}
          >
            <School size={18} />
            Classrooms
          </div>

          <div className="staff-menu-item">
            <BookOpen size={18} />
            Academic Management
            </div>

            <div
            className="staff-menu-item active"
            onClick={() => navigate("/academic-years")}
            >
            <CalendarDays size={18} />
            Academic Years
            </div>

            <div
            className="staff-menu-item"
            onClick={() => navigate("/courses")}
            >
            <BookOpen size={18} />
            Courses
            </div>
        </nav>

        <button
          className="staff-logout"
          onClick={handleLogout}
        >
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="staff-main">
        <header className="staff-header">
          <div className="staff-header-left">
            <h2 className="staff-header-title">
              Academic Year Management
            </h2>
          </div>
        </header>

        <section className="staff-content">
          <div className="staff-page-heading">
            <div>
              <h3>Academic Years</h3>
              <p>Manage your institution's academic years.</p>
            </div>

            <div className="course-heading-actions">
              <button
                className="staff-refresh-button"
                onClick={fetchAcademicYears}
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
                Add Academic Year
              </button>
            </div>
          </div>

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

          {error && !showAddForm && !showEditForm && (
            <div className="staff-error">{error}</div>
          )}

          <div className="staff-search-box">
            <Search size={18} />
            <input
              type="text"
              className="staff-search-input"
              placeholder="Search academic year or status..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
            />
          </div>

          <div className="staff-table-container">
            <table className="staff-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Academic Year</th>
                  <th>Start Date</th>
                  <th>End Date</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="6" className="staff-center-text">
                      Loading academic years...
                    </td>
                  </tr>
                ) : filteredAcademicYears.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="staff-center-text">
                      No academic years found.
                    </td>
                  </tr>
                ) : (
                  filteredAcademicYears.map((item, index) => (
                    <tr key={item.academicYearId}>
                      <td>{index + 1}</td>
                      <td>{item.academicYear}</td>
                      <td>{item.startDate}</td>
                      <td>{item.endDate}</td>
                      <td>
                        <span
                          className={`staff-status-badge ${
                            item.status === "ACTIVE"
                              ? "staff-status-active"
                              : "staff-status-inactive"
                          }`}
                        >
                          {item.status}
                        </span>
                      </td>
                      <td className="staff-action-cell">
                        <button
                          className="staff-edit-button"
                          title="Edit"
                          onClick={() => openEditForm(item)}
                        >
                          <Pencil size={16} />
                        </button>

                        <button
                          className="staff-delete-button"
                          title="Delete"
                          onClick={() =>
                            handleDeleteAcademicYear(item)
                          }
                        >
                          <Trash2 size={16} />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </section>
      </main>

      {(showAddForm || showEditForm) && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">
            <div className="staff-modal-header">
              <h3>
                {showAddForm
                  ? "Add Academic Year"
                  : "Update Academic Year"}
              </h3>

              <button
                className="staff-close-button"
                onClick={closeForms}
              >
                <X size={20} />
              </button>
            </div>

            <form
              onSubmit={
                showAddForm
                  ? handleAddAcademicYear
                  : handleUpdateAcademicYear
              }
            >
              {renderAcademicYearFields()}

              {error && (
                <div className="staff-error">{error}</div>
              )}

              <div className="staff-modal-actions">
                <button
                  type="button"
                  className="staff-cancel-button"
                  onClick={closeForms}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="staff-save-button"
                  disabled={saving}
                >
                  {saving
                    ? "Saving..."
                    : showAddForm
                    ? "Add Academic Year"
                    : "Update Academic Year"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default AcademicYearManagement;
