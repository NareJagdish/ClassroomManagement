import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowLeft, Pencil, Plus, RefreshCw, Trash2, X } from "lucide-react";

import {
  createProgram,
  deleteProgram,
  getAllDepartments,
  getAllPrograms,
  updateProgram,
} from "../../services/dashboardService";

import "./StaffManagement.css";

const emptyProgram = {
  departmentId: "",
  programName: "",
  programCode: "",
  durationYears: "",
  status: "ACTIVE",
};

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

function ProgramManagement() {
  const navigate = useNavigate();
  const [programs, setPrograms] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [editingProgram, setEditingProgram] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [formData, setFormData] = useState(emptyProgram);

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");
      const [programResponse, departmentResponse] = await Promise.all([
        getAllPrograms(),
        getAllDepartments(),
      ]);
      setPrograms(programResponse.data);
      setDepartments(departmentResponse.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to load program data."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => Promise.all([getAllPrograms(), getAllDepartments()]))
      .then(([programResponse, departmentResponse]) => {
        if (active) {
          setPrograms(programResponse.data);
          setDepartments(departmentResponse.data);
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(requestError, "Unable to load program data."));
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
    setEditingProgram(null);
    setFormData(emptyProgram);
    setError("");
  };

  const openEdit = (program) => {
    setFormOpen(true);
    setEditingProgram(program);
    setFormData({
      departmentId: String(program.departmentId),
      programName: program.programName,
      programCode: program.programCode,
      durationYears: String(program.durationYears),
      status: program.status,
    });
    setError("");
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");
    setSaving(true);

    const program = {
      ...formData,
      departmentId: Number(formData.departmentId),
      durationYears: Number(formData.durationYears),
      programName: formData.programName.trim(),
      programCode: formData.programCode.trim(),
    };

    try {
      if (editingProgram) {
        await updateProgram(editingProgram.programId, program);
        setMessage("Program updated.");
      } else {
        await createProgram(program);
        setMessage("Program created.");
      }
      closeForm();
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to save program."));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (program) => {
    if (!window.confirm(`Delete ${program.programName}?`)) {
      return;
    }
    setError("");
    setMessage("");
    try {
      await deleteProgram(program.programId);
      setMessage("Program deleted.");
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to delete program. It may be linked to other records."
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

  const updateField = (event) => {
    const { name, value } = event.target;
    setFormData((previous) => ({ ...previous, [name]: value }));
  };

  const departmentNames = new Map(
    departments.map((department) => [
      department.departmentId,
      department.departmentName,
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
          <button className="staff-menu-item active" type="button">
            Programs
          </button>
          <button
            className="staff-menu-item"
            onClick={() => navigate("/program-years")}
          >
            Program years
          </button>
        </nav>
        <button className="staff-logout" onClick={handleLogout}>Sign out</button>
      </aside>

      <main className="staff-main">
        <header className="staff-header">
          <h2 className="staff-header-title">Program Management</h2>
        </header>
        <section className="staff-content">
          <div className="staff-page-heading">
            <div>
              <h3>Programs</h3>
              <p>Manage degree programs and their owning departments.</p>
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
                disabled={departments.length === 0}
                onClick={() => {
                  setFormData(emptyProgram);
                  setEditingProgram(null);
                  setFormOpen(true);
                  setError("");
                }}
              >
                <Plus size={16} />
                Add program
              </button>
            </div>
          </div>

          {error && !formOpen && (
            <div className="staff-error" role="alert">{error}</div>
          )}
          {message && <div className="staff-message" role="status">{message}</div>}

          <div className="staff-table-container">
            <table className="staff-table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Program</th>
                  <th>Department</th>
                  <th>Duration</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="6" className="staff-center-text">Loading programs...</td></tr>
                ) : programs.length === 0 ? (
                  <tr><td colSpan="6" className="staff-center-text">No programs found.</td></tr>
                ) : programs.map((program) => (
                  <tr key={program.programId}>
                    <td>{program.programCode}</td>
                    <td>{program.programName}</td>
                    <td>{departmentNames.get(program.departmentId) || `Department #${program.departmentId}`}</td>
                    <td>{program.durationYears} years</td>
                    <td>{program.status}</td>
                    <td className="staff-action-cell">
                      <button
                        type="button"
                        className="staff-edit-button"
                        title="Edit program"
                        onClick={() => openEdit(program)}
                      >
                        <Pencil size={16} />
                      </button>
                      <button
                        type="button"
                        className="staff-delete-button"
                        title="Delete program"
                        onClick={() => handleDelete(program)}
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
              <h3>{editingProgram ? "Edit program" : "Add program"}</h3>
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
                <label className="staff-form-label" htmlFor="programName">Program name *</label>
                <input
                  id="programName"
                  className="staff-form-input"
                  name="programName"
                  maxLength={150}
                  required
                  value={formData.programName}
                  onChange={updateField}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="programCode">Program code *</label>
                <input
                  id="programCode"
                  className="staff-form-input"
                  name="programCode"
                  maxLength={30}
                  required
                  value={formData.programCode}
                  onChange={updateField}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="departmentId">Department *</label>
                <select
                  id="departmentId"
                  className="staff-form-input"
                  name="departmentId"
                  required
                  value={formData.departmentId}
                  onChange={updateField}
                >
                  <option value="">Select department</option>
                  {departments.filter((department) => department.status === "ACTIVE")
                    .map((department) => (
                      <option key={department.departmentId} value={department.departmentId}>
                        {department.departmentName}
                      </option>
                    ))}
                </select>
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="durationYears">Duration (years) *</label>
                <input
                  id="durationYears"
                  type="number"
                  min="1"
                  max="10"
                  className="staff-form-input"
                  name="durationYears"
                  required
                  value={formData.durationYears}
                  onChange={updateField}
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
                  disabled={saving || departments.length === 0}
                >
                  {saving ? "Saving..." : "Save program"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default ProgramManagement;
