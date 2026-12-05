import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowLeft, Pencil, Plus, RefreshCw, Trash2, X } from "lucide-react";

import {
  createSemester,
  deleteSemester,
  getAllAcademicYears,
  getAllSemesters,
  updateSemester,
} from "../../services/dashboardService";

import "./StaffManagement.css";

const emptySemester = {
  academicYearId: "",
  semesterNo: "",
  startDate: "",
  endDate: "",
  status: "ACTIVE",
};

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

function SemesterManagement() {
  const navigate = useNavigate();
  const [semesters, setSemesters] = useState([]);
  const [academicYears, setAcademicYears] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [formOpen, setFormOpen] = useState(false);
  const [editingSemester, setEditingSemester] = useState(null);
  const [formData, setFormData] = useState(emptySemester);

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");
      const [semesterResponse, yearResponse] = await Promise.all([
        getAllSemesters(),
        getAllAcademicYears(),
      ]);
      setSemesters(semesterResponse.data);
      setAcademicYears(yearResponse.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to load semesters."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => Promise.all([getAllSemesters(), getAllAcademicYears()]))
      .then(([semesterResponse, yearResponse]) => {
        if (active) {
          setSemesters(semesterResponse.data);
          setAcademicYears(yearResponse.data);
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(requestError, "Unable to load semesters."));
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  const closeForm = () => {
    setFormOpen(false);
    setEditingSemester(null);
    setFormData(emptySemester);
    setError("");
  };

  const openAdd = () => {
    setEditingSemester(null);
    setFormData(emptySemester);
    setError("");
    setFormOpen(true);
  };

  const openEdit = (semester) => {
    setEditingSemester(semester);
    setFormData({
      academicYearId: String(semester.academicYearId),
      semesterNo: String(semester.semesterNo),
      startDate: semester.startDate,
      endDate: semester.endDate,
      status: semester.status,
    });
    setError("");
    setFormOpen(true);
  };

  const updateField = (event) => {
    const { name, value } = event.target;
    setFormData((previous) => ({ ...previous, [name]: value }));
  };

  const selectedAcademicYear = academicYears.find(
    (year) => String(year.academicYearId) === formData.academicYearId
  );

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");

    if (formData.startDate >= formData.endDate) {
      setError("End date must be after start date.");
      return;
    }
    if (!selectedAcademicYear) {
      setError("Select a valid academic year.");
      return;
    }
    if (formData.startDate < selectedAcademicYear.startDate
        || formData.endDate > selectedAcademicYear.endDate) {
      setError("Semester dates must be within the selected academic year.");
      return;
    }

    setSaving(true);
    const semester = {
      ...formData,
      academicYearId: Number(formData.academicYearId),
      semesterNo: Number(formData.semesterNo),
    };

    try {
      if (editingSemester) {
        await updateSemester(editingSemester.semesterId, semester);
        setMessage("Semester updated.");
      } else {
        await createSemester(semester);
        setMessage("Semester created.");
      }
      closeForm();
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to save semester. Check for duplicate semester numbers."
      ));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (semester) => {
    if (!window.confirm(`Delete semester ${semester.semesterNo}?`)) {
      return;
    }
    setError("");
    setMessage("");
    try {
      await deleteSemester(semester.semesterId);
      setMessage("Semester deleted.");
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to delete semester. It may be linked to schedules."
      ));
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  const academicYearNames = new Map(
    academicYears.map((year) => [
      year.academicYearId,
      year.academicYear,
    ])
  );

  return (
    <div className="staff-container">
      <aside className="staff-sidebar">
        <div className="staff-logo"><span>Classroom</span></div>
        <nav className="staff-menu">
          <button className="staff-menu-item" onClick={() => navigate("/dashboard")}>
            <ArrowLeft size={18} />
            Admin dashboard
          </button>
          <button className="staff-menu-item" onClick={() => navigate("/program-years")}>
            Program years
          </button>
          <button className="staff-menu-item active" type="button">
            Semesters
          </button>
        </nav>
        <button className="staff-logout" onClick={handleLogout}>Sign out</button>
      </aside>

      <main className="staff-main">
        <header className="staff-header">
          <h2 className="staff-header-title">Semester Management</h2>
        </header>
        <section className="staff-content">
          <div className="staff-page-heading">
            <div>
              <h3>Semesters</h3>
              <p>Set semester dates used to generate dated timetable sessions.</p>
            </div>
            <div className="course-heading-actions">
              <button
                type="button"
                className="staff-refresh-button"
                onClick={loadData}
                disabled={loading}
              >
                <RefreshCw size={16} />
                Refresh
              </button>
              <button
                type="button"
                className="staff-save-button"
                onClick={openAdd}
                disabled={!academicYears.length}
              >
                <Plus size={16} />
                Add semester
              </button>
            </div>
          </div>

          {error && !formOpen && <div className="staff-error" role="alert">{error}</div>}
          {message && <div className="staff-message" role="status">{message}</div>}
          {!academicYears.length && !loading && (
            <div className="staff-error">
              Create an academic year before adding semesters.
            </div>
          )}

          <div className="staff-table-container">
            <table className="staff-table">
              <thead>
                <tr>
                  <th>Academic year</th>
                  <th>Semester</th>
                  <th>Start date</th>
                  <th>End date</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="6" className="staff-center-text">Loading semesters...</td></tr>
                ) : semesters.length === 0 ? (
                  <tr><td colSpan="6" className="staff-center-text">No semesters found.</td></tr>
                ) : semesters.map((semester) => (
                  <tr key={semester.semesterId}>
                    <td>{academicYearNames.get(semester.academicYearId) || `Year #${semester.academicYearId}`}</td>
                    <td>{semester.semesterNo}</td>
                    <td>{semester.startDate}</td>
                    <td>{semester.endDate}</td>
                    <td>{semester.status}</td>
                    <td className="staff-action-cell">
                      <button
                        type="button"
                        className="staff-edit-button"
                        title="Edit semester"
                        onClick={() => openEdit(semester)}
                      >
                        <Pencil size={16} />
                      </button>
                      <button
                        type="button"
                        className="staff-delete-button"
                        title="Delete semester"
                        onClick={() => handleDelete(semester)}
                      >
                        <Trash2 size={16} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </main>

      {formOpen && (
        <div className="staff-modal-overlay">
          <div className="staff-modal">
            <div className="staff-modal-header">
              <h3>{editingSemester ? "Edit semester" : "Add semester"}</h3>
              <button
                type="button"
                className="staff-close-button"
                onClick={closeForm}
                aria-label="Close form"
              >
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="academicYearId">Academic year *</label>
                <select
                  id="academicYearId"
                  className="staff-form-input"
                  name="academicYearId"
                  required
                  value={formData.academicYearId}
                  onChange={updateField}
                >
                  <option value="">Select academic year</option>
                  {academicYears.filter((year) => (
                    year.status === "ACTIVE"
                    || String(year.academicYearId) === formData.academicYearId
                  ))
                    .map((year) => (
                      <option key={year.academicYearId} value={year.academicYearId}>
                        {year.academicYear}{year.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}
                      </option>
                    ))}
                </select>
                {selectedAcademicYear && (
                  <small>
                    Dates must be within {selectedAcademicYear.startDate} and {selectedAcademicYear.endDate}.
                  </small>
                )}
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="semesterNo">Semester number *</label>
                <input
                  id="semesterNo"
                  className="staff-form-input"
                  type="number"
                  min="1"
                  max="20"
                  name="semesterNo"
                  required
                  value={formData.semesterNo}
                  onChange={updateField}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="startDate">Start date *</label>
                <input
                  id="startDate"
                  className="staff-form-input"
                  type="date"
                  min={selectedAcademicYear?.startDate}
                  max={selectedAcademicYear?.endDate}
                  required
                  value={formData.startDate}
                  onChange={(event) =>
                    setFormData((previous) => ({
                      ...previous,
                      startDate: event.target.value,
                    }))}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="endDate">End date *</label>
                <input
                  id="endDate"
                  className="staff-form-input"
                  type="date"
                  min={selectedAcademicYear?.startDate}
                  max={selectedAcademicYear?.endDate}
                  required
                  value={formData.endDate}
                  onChange={(event) =>
                    setFormData((previous) => ({
                      ...previous,
                      endDate: event.target.value,
                    }))}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="status">Status *</label>
                <select
                  id="status"
                  className="staff-form-input"
                  name="status"
                  value={formData.status}
                  onChange={updateField}
                >
                  <option value="ACTIVE">ACTIVE</option>
                  <option value="NON_ACTIVE">NON_ACTIVE</option>
                </select>
              </div>
              {error && <div className="staff-error" role="alert">{error}</div>}
              <div className="staff-modal-actions">
                <button
                  type="button"
                  className="staff-cancel-button"
                  onClick={closeForm}
                  disabled={saving}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="staff-save-button"
                  disabled={saving || !academicYears.length}
                >
                  {saving ? "Saving..." : "Save semester"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default SemesterManagement;
