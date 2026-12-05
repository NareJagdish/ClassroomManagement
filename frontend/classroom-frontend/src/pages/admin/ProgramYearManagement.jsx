import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowLeft, Pencil, Plus, RefreshCw, Trash2, X } from "lucide-react";

import {
  createProgramYear,
  deleteProgramYear,
  getAllProgramYears,
  getAllPrograms,
  updateProgramYear,
} from "../../services/dashboardService";

import "./StaffManagement.css";

const emptyYear = {
  programId: "",
  yearName: "",
  yearNumber: "",
  status: "ACTIVE",
};

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

function ProgramYearManagement() {
  const navigate = useNavigate();
  const [programYears, setProgramYears] = useState([]);
  const [programs, setPrograms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [formOpen, setFormOpen] = useState(false);
  const [editingYear, setEditingYear] = useState(null);
  const [formData, setFormData] = useState(emptyYear);

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");
      const [yearsResponse, programsResponse] = await Promise.all([
        getAllProgramYears(),
        getAllPrograms(),
      ]);
      setProgramYears(yearsResponse.data);
      setPrograms(programsResponse.data);
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to load program years."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => Promise.all([getAllProgramYears(), getAllPrograms()]))
      .then(([yearsResponse, programsResponse]) => {
        if (active) {
          setProgramYears(yearsResponse.data);
          setPrograms(programsResponse.data);
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(requestError, "Unable to load program years."));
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
    setEditingYear(null);
    setFormData(emptyYear);
    setError("");
  };

  const openAdd = () => {
    setEditingYear(null);
    setFormData(emptyYear);
    setError("");
    setFormOpen(true);
  };

  const openEdit = (programYear) => {
    setEditingYear(programYear);
    setFormData({
      programId: String(programYear.programId),
      yearName: programYear.yearName,
      yearNumber: String(programYear.yearNumber),
      status: programYear.status,
    });
    setError("");
    setFormOpen(true);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");
    setSaving(true);
    const data = {
      ...formData,
      programId: Number(formData.programId),
      yearNumber: Number(formData.yearNumber),
      yearName: formData.yearName.trim(),
    };

    try {
      if (editingYear) {
        await updateProgramYear(editingYear.programYearId, data);
        setMessage("Program year updated.");
      } else {
        await createProgramYear(data);
        setMessage("Program year created.");
      }
      closeForm();
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to save program year. Check for duplicate year numbers."
      ));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (programYear) => {
    if (!window.confirm(`Delete ${programYear.yearName}?`)) {
      return;
    }
    setError("");
    setMessage("");
    try {
      await deleteProgramYear(programYear.programYearId);
      setMessage("Program year deleted.");
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to delete program year. It may be linked to other records."
      ));
    }
  };

  const updateField = (event) => {
    const { name, value } = event.target;
    setFormData((previous) => ({ ...previous, [name]: value }));
  };

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  const programNames = new Map(
    programs.map((program) => [program.programId, program.programName])
  );
  const selectedProgram = programs.find(
    (program) => String(program.programId) === formData.programId
  );
  const maxYear = selectedProgram?.durationYears || 10;

  return (
    <div className="staff-container">
      <aside className="staff-sidebar">
        <div className="staff-logo"><span>Classroom</span></div>
        <nav className="staff-menu">
          <button className="staff-menu-item" onClick={() => navigate("/dashboard")}>
            <ArrowLeft size={18} />
            Admin dashboard
          </button>
          <button className="staff-menu-item" onClick={() => navigate("/programs")}>
            Programs
          </button>
          <button className="staff-menu-item active" type="button">
            Program years
          </button>
          <button
            className="staff-menu-item"
            onClick={() => navigate("/semesters")}
          >
            Semesters
          </button>
        </nav>
        <button className="staff-logout" onClick={handleLogout}>Sign out</button>
      </aside>

      <main className="staff-main">
        <header className="staff-header">
          <h2 className="staff-header-title">Program Year Management</h2>
        </header>
        <section className="staff-content">
          <div className="staff-page-heading">
            <div>
              <h3>Program years</h3>
              <p>Define year levels, such as FY, SY, and TY, for each program.</p>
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
                disabled={!programs.length}
              >
                <Plus size={16} />
                Add program year
              </button>
            </div>
          </div>

          {error && !formOpen && <div className="staff-error" role="alert">{error}</div>}
          {message && <div className="staff-message" role="status">{message}</div>}
          {!programs.length && !loading && (
            <div className="staff-error">
              Create a program before adding its year levels.
            </div>
          )}

          <div className="staff-table-container">
            <table className="staff-table">
              <thead>
                <tr>
                  <th>Program</th>
                  <th>Year name</th>
                  <th>Year number</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="5" className="staff-center-text">Loading program years...</td></tr>
                ) : programYears.length === 0 ? (
                  <tr><td colSpan="5" className="staff-center-text">No program years found.</td></tr>
                ) : programYears.map((programYear) => (
                  <tr key={programYear.programYearId}>
                    <td>{programNames.get(programYear.programId) || `Program #${programYear.programId}`}</td>
                    <td>{programYear.yearName}</td>
                    <td>{programYear.yearNumber}</td>
                    <td>{programYear.status}</td>
                    <td className="staff-action-cell">
                      <button
                        type="button"
                        className="staff-edit-button"
                        title="Edit program year"
                        onClick={() => openEdit(programYear)}
                      >
                        <Pencil size={16} />
                      </button>
                      <button
                        type="button"
                        className="staff-delete-button"
                        title="Delete program year"
                        onClick={() => handleDelete(programYear)}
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
              <h3>{editingYear ? "Edit program year" : "Add program year"}</h3>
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
                <label className="staff-form-label" htmlFor="programId">Program *</label>
                <select
                  id="programId"
                  className="staff-form-input"
                  name="programId"
                  required
                  value={formData.programId}
                  onChange={(event) => {
                    setFormData((previous) => ({
                      ...previous,
                      programId: event.target.value,
                      yearName: "",
                      yearNumber: "",
                    }));
                  }}
                >
                  <option value="">Select a program</option>
                  {programs.filter((program) => program.status === "ACTIVE")
                    .map((program) => (
                      <option key={program.programId} value={program.programId}>
                        {program.programName}
                      </option>
                    ))}
                </select>
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="yearName">Year name *</label>
                <input
                  id="yearName"
                  className="staff-form-input"
                  name="yearName"
                  maxLength={20}
                  placeholder="FY, SY, or TY"
                  required
                  value={formData.yearName}
                  onChange={updateField}
                />
              </div>
              <div className="mb-3">
                <label className="staff-form-label" htmlFor="yearNumber">Year number *</label>
                <input
                  id="yearNumber"
                  type="number"
                  className="staff-form-input"
                  name="yearNumber"
                  min="1"
                  max={maxYear}
                  required
                  value={formData.yearNumber}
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
                  disabled={saving || !programs.length}
                >
                  {saving ? "Saving..." : "Save program year"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default ProgramYearManagement;
