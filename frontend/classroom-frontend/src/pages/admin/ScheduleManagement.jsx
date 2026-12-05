import { useEffect, useState } from "react";
import { Pencil, Plus, RefreshCw, Trash2, X } from "lucide-react";

import {
  createPracticalAssignment,
  createPracticalSchedule,
  createTeachingAssignment,
  createWeeklySchedule,
  deletePracticalAssignment,
  deletePracticalSchedule,
  deleteTeachingAssignment,
  deleteWeeklySchedule,
  generateClassSessions,
  generatePracticalSessions,
  getAllAcademicYears,
  getAllClassrooms,
  getAllCourses,
  getAllPracticalAssignments,
  getAllPracticalLabs,
  getAllPracticalSchedules,
  getAllProgramYears,
  getAllPrograms,
  getAllSemesters,
  getAllStaff,
  getAllTeachingAssignments,
  getAllWeeklySchedules,
  updatePracticalAssignment,
  updatePracticalSchedule,
  updateTeachingAssignment,
  updateWeeklySchedule,
} from "../../services/dashboardService";

import "./StaffManagement.css";
import AdminSidebar from "../../components/AdminSidebar";

const TABS = [
  { id: "teachingAssignments", label: "Lecture subject assignments" },
  { id: "weeklySchedules", label: "Lecture schedules" },
  { id: "practicalAssignments", label: "Practical subject assignments" },
  { id: "practicalSchedules", label: "Practical schedules" },
];

const EMPTY_DATA = {
  academicYears: [],
  classrooms: [],
  courses: [],
  practicalAssignments: [],
  practicalLabs: [],
  practicalSchedules: [],
  programYears: [],
  programs: [],
  semesters: [],
  staff: [],
  teachingAssignments: [],
  weeklySchedules: [],
};

const EMPTY_FORM = {
  staffId: "",
  programYearId: "",
  courseId: "",
  semesterId: "",
  assignmentId: "",
  practicalAssignmentId: "",
  dayOfWeek: "",
  startTime: "",
  endTime: "",
  classroomId: "",
  labId: "",
};

const DAYS = [
  "Monday",
  "Tuesday",
  "Wednesday",
  "Thursday",
  "Friday",
  "Saturday",
  "Sunday",
];

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

const formatTime = (time) => time?.slice(0, 5) || "";

function ScheduleManagement() {
  const [data, setData] = useState(EMPTY_DATA);
  const [tab, setTab] = useState("teachingAssignments");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [formOpen, setFormOpen] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
  const [formData, setFormData] = useState(EMPTY_FORM);

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");
      const responses = await Promise.all([
        getAllAcademicYears(),
        getAllClassrooms(),
        getAllCourses(),
        getAllPracticalAssignments(),
        getAllPracticalLabs(),
        getAllPracticalSchedules(),
        getAllProgramYears(),
        getAllPrograms(),
        getAllSemesters(),
        getAllStaff(),
        getAllTeachingAssignments(),
        getAllWeeklySchedules(),
      ]);
      const keys = Object.keys(EMPTY_DATA);
      setData(Object.fromEntries(keys.map((key, index) => [
        key,
        responses[index].data || [],
      ])));
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to load timetable data."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => Promise.all([
        getAllAcademicYears(),
        getAllClassrooms(),
        getAllCourses(),
        getAllPracticalAssignments(),
        getAllPracticalLabs(),
        getAllPracticalSchedules(),
        getAllProgramYears(),
        getAllPrograms(),
        getAllSemesters(),
        getAllStaff(),
        getAllTeachingAssignments(),
        getAllWeeklySchedules(),
      ]))
      .then((responses) => {
        if (active) {
          const keys = Object.keys(EMPTY_DATA);
          setData(Object.fromEntries(keys.map((key, index) => [
            key,
            responses[index].data || [],
          ])));
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(requestError, "Unable to load timetable data."));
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

  const programYearLabel = (programYear) => {
    const program = data.programs.find(
      (item) => item.programId === programYear.programId
    );
    return `${program?.programName || `Stream #${programYear.programId}`} - ${programYear.yearName}`;
  };

  const semesterLabel = (semester) => {
    const year = data.academicYears.find(
      (item) => item.academicYearId === semester.academicYearId
    );
    return `${year?.academicYear || `Year #${semester.academicYearId}`} - Semester ${semester.semesterNo}`;
  };

  const assignmentLabel = (assignment, isPractical) => {
    const staff = data.staff.find((item) => item.staffId === assignment.staffId);
    const programYear = data.programYears.find(
      (item) => item.programYearId === assignment.programYearId
    );
    const course = data.courses.find((item) => item.courseId === assignment.courseId);
    const semester = data.semesters.find(
      (item) => item.semesterId === assignment.semesterId
    );
    const id = isPractical
      ? assignment.practicalAssignmentId
      : assignment.assignmentId;
    return `${course?.courseCode || `Assignment #${id}`} - ${programYear ? programYearLabel(programYear) : "Study year"} - ${staff?.staffName || "Teacher"} - ${semester ? semesterLabel(semester) : "Semester"}`;
  };

  const getFields = () => {
    if (tab === "teachingAssignments" || tab === "practicalAssignments") {
      const isPractical = tab === "practicalAssignments";
      const currentCourseTypes = isPractical
        ? ["PRACTICAL", "BOTH"]
        : ["THEORY", "BOTH"];
      const selectedId = (name) => formData[name];
      return [
        {
          name: "staffId",
          label: "Teaching staff",
          options: data.staff
            .filter((item) => (
              (item.role === "TEACHING" && item.status === "ACTIVE")
              || String(item.staffId) === selectedId("staffId")
            ))
            .map((item) => ({
              value: item.staffId,
              label: `${item.employeeCode} - ${item.staffName}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`,
            })),
        },
        {
          name: "programYearId",
          label: "Study year",
          options: data.programYears
            .filter((item) => (
              item.status === "ACTIVE"
              || String(item.programYearId) === selectedId("programYearId")
            ))
            .map((item) => ({
              value: item.programYearId,
              label: `${programYearLabel(item)}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`,
            })),
        },
        {
          name: "courseId",
          label: "Subject",
          options: data.courses
            .filter((item) => (
              (item.status === "ACTIVE" && currentCourseTypes.includes(item.courseType))
              || String(item.courseId) === selectedId("courseId")
            ))
            .map((item) => ({
              value: item.courseId,
              label: `${item.courseCode} - ${item.courseName}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`,
            })),
        },
        {
          name: "semesterId",
          label: "Semester",
          options: data.semesters
            .filter((item) => (
              (item.status === "ACTIVE"
                && data.academicYears.some(
                  (year) => year.academicYearId === item.academicYearId
                    && year.status === "ACTIVE"
                ))
              || String(item.semesterId) === selectedId("semesterId")
            ))
            .map((item) => ({
              value: item.semesterId,
              label: `${semesterLabel(item)}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`,
            })),
        },
      ];
    }

    const isPracticalSchedule = tab === "practicalSchedules";
    const assignmentKey = isPracticalSchedule
      ? "practicalAssignmentId"
      : "assignmentId";
    const assignmentDataKey = isPracticalSchedule
      ? "practicalAssignments"
      : "teachingAssignments";
    const assignmentIdKey = isPracticalSchedule
      ? "practicalAssignmentId"
      : "assignmentId";
    const resourceKey = isPracticalSchedule ? "labId" : "classroomId";
    const resourceDataKey = isPracticalSchedule ? "practicalLabs" : "classrooms";
    const resourceIdKey = isPracticalSchedule ? "labId" : "classroomId";

    return [
      {
        name: assignmentKey,
        label: isPracticalSchedule ? "Practical subject assignment" : "Teaching subject assignment",
        options: data[assignmentDataKey].map((item) => ({
          value: item[assignmentIdKey],
          label: assignmentLabel(item, isPracticalSchedule),
        })),
      },
      {
        name: "dayOfWeek",
        label: "Day of week",
        options: DAYS.map((day, index) => ({ value: index + 1, label: day })),
      },
      {
        name: resourceKey,
        label: isPracticalSchedule ? "Practical lab" : "Classroom",
        options: data[resourceDataKey]
          .filter((item) => (
            item.status === "ACTIVE"
            || String(item[resourceIdKey]) === formData[resourceKey]
          ))
          .map((item) => ({
            value: item[resourceIdKey],
            label: isPracticalSchedule
              ? `${item.labCode} - ${item.labName}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`
              : `${item.roomNo} - ${item.buildingName}${item.status !== "ACTIVE" ? " (NON_ACTIVE)" : ""}`,
          })),
      },
    ];
  };

  const openAdd = () => {
    setEditingItem(null);
    setFormData(EMPTY_FORM);
    setError("");
    setMessage("");
    setFormOpen(true);
  };

  const openEdit = (item) => {
    setEditingItem(item);
    setFormData({
      ...EMPTY_FORM,
      ...item,
      staffId: item.staffId ? String(item.staffId) : "",
      programYearId: item.programYearId ? String(item.programYearId) : "",
      courseId: item.courseId ? String(item.courseId) : "",
      semesterId: item.semesterId ? String(item.semesterId) : "",
      assignmentId: item.assignmentId ? String(item.assignmentId) : "",
      practicalAssignmentId: item.practicalAssignmentId
        ? String(item.practicalAssignmentId)
        : "",
      dayOfWeek: item.dayOfWeek ? String(item.dayOfWeek) : "",
      classroomId: item.classroomId ? String(item.classroomId) : "",
      labId: item.labId ? String(item.labId) : "",
      startTime: formatTime(item.startTime),
      endTime: formatTime(item.endTime),
    });
    setError("");
    setMessage("");
    setFormOpen(true);
  };

  const closeForm = () => {
    setFormOpen(false);
    setEditingItem(null);
    setFormData(EMPTY_FORM);
    setError("");
  };

  const getIdField = () => {
    if (tab === "teachingAssignments") return "assignmentId";
    if (tab === "weeklySchedules") return "scheduleId";
    if (tab === "practicalAssignments") return "practicalAssignmentId";
    return "practicalScheduleId";
  };

  const makePayload = () => {
    if (tab === "teachingAssignments" || tab === "practicalAssignments") {
      return {
        staffId: Number(formData.staffId),
        programYearId: Number(formData.programYearId),
        courseId: Number(formData.courseId),
        semesterId: Number(formData.semesterId),
      };
    }

    if (tab === "weeklySchedules") {
      return {
        assignmentId: Number(formData.assignmentId),
        dayOfWeek: Number(formData.dayOfWeek),
        startTime: formData.startTime,
        endTime: formData.endTime,
        classroomId: Number(formData.classroomId),
      };
    }

    return {
      practicalAssignmentId: Number(formData.practicalAssignmentId),
      dayOfWeek: Number(formData.dayOfWeek),
      startTime: formData.startTime,
      endTime: formData.endTime,
      labId: Number(formData.labId),
    };
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");
    if (
      (tab === "weeklySchedules" || tab === "practicalSchedules")
      && formData.endTime <= formData.startTime
    ) {
      setError("End time must be after start time.");
      return;
    }

    setSaving(true);
    const payload = makePayload();
    const id = editingItem?.[getIdField()];
    const actions = {
      teachingAssignments: [createTeachingAssignment, updateTeachingAssignment],
      weeklySchedules: [createWeeklySchedule, updateWeeklySchedule],
      practicalAssignments: [createPracticalAssignment, updatePracticalAssignment],
      practicalSchedules: [createPracticalSchedule, updatePracticalSchedule],
    };
    try {
      let savedItem;
      if (editingItem) {
        const response = await actions[tab][1](id, payload);
        savedItem = response.data;
      } else {
        const response = await actions[tab][0](payload);
        savedItem = response.data;
      }

      let generationError = "";
      let successMessage = "Timetable record saved.";
      const isLectureSchedule = tab === "weeklySchedules";
      const isPracticalSchedule = tab === "practicalSchedules";
      if (isLectureSchedule || isPracticalSchedule) {
        const scheduleId = isLectureSchedule
          ? savedItem.scheduleId
          : savedItem.practicalScheduleId;
        const generateSessions = isLectureSchedule
          ? generateClassSessions
          : generatePracticalSessions;
        const sessionType = isLectureSchedule ? "lecture" : "practical";
        try {
          const response = await generateSessions(scheduleId);
          const count = response.data?.length || 0;
          successMessage = count
            ? `${sessionType} schedule saved; generated ${count} dated session${count === 1 ? "" : "s"}.`
            : `${sessionType} schedule saved; no new sessions were needed.`;
        } catch (requestError) {
          generationError = getErrorMessage(
            requestError,
            `Unable to generate dated ${sessionType} sessions.`
          );
        }
      }

      closeForm();
      await loadData();
      if (generationError) {
        const sessionType = isLectureSchedule ? "lecture" : "practical";
        setError(`${sessionType} schedule saved, but session generation failed: ${generationError}`);
      } else {
        setMessage(successMessage);
      }
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to save. Check the selected values and timetable conflicts."
      ));
    } finally {
      setSaving(false);
    }
  };

  const getItems = () => data[tab];

  const handleDelete = async (item) => {
    const id = item[getIdField()];
    if (!window.confirm("Delete this timetable record?")) return;
    setError("");
    setMessage("");
    const actions = {
      teachingAssignments: deleteTeachingAssignment,
      weeklySchedules: deleteWeeklySchedule,
      practicalAssignments: deletePracticalAssignment,
      practicalSchedules: deletePracticalSchedule,
    };
    try {
      await actions[tab](id);
      setMessage("Timetable record deleted.");
      await loadData();
    } catch (requestError) {
      setError(getErrorMessage(
        requestError,
        "Unable to delete. This record may be linked to a schedule or session."
      ));
    }
  };

  const handleGenerate = async (schedule) => {
    const id = schedule[getIdField()];
    const action = tab === "weeklySchedules"
      ? generateClassSessions
      : generatePracticalSessions;
    setError("");
    setMessage("");
    try {
      const response = await action(id);
      const count = response.data?.length || 0;
      setMessage(count
        ? `Generated ${count} dated session${count === 1 ? "" : "s"}.`
        : "No new sessions generated; existing sessions are up to date.");
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to generate dated sessions."));
    }
  };

  const getColumns = () => {
    if (tab === "teachingAssignments" || tab === "practicalAssignments") {
      const isPractical = tab === "practicalAssignments";
      return [{
        label: "Assignment",
        value: (item) => assignmentLabel(item, isPractical),
      }];
    }
    const isPractical = tab === "practicalSchedules";
    const assignmentField = isPractical
      ? "practicalAssignmentId"
      : "assignmentId";
    const assignmentArray = isPractical
      ? data.practicalAssignments
      : data.teachingAssignments;
    const assignmentIdField = isPractical
      ? "practicalAssignmentId"
      : "assignmentId";
    const resourceField = isPractical ? "labId" : "classroomId";
    const resourceArray = isPractical ? data.practicalLabs : data.classrooms;
    return [
      {
        label: isPractical ? "Practical assignment" : "Teaching assignment",
        value: (item) => {
          const assignment = assignmentArray.find(
            (entry) => entry[assignmentIdField] === item[assignmentField]
          );
          return assignment
            ? assignmentLabel(assignment, isPractical)
            : `Assignment #${item[assignmentField]}`;
        },
      },
      {
        label: "Day",
        value: (item) => DAYS[item.dayOfWeek - 1] || item.dayOfWeek,
      },
      {
        label: "Time",
        value: (item) => `${formatTime(item.startTime)} - ${formatTime(item.endTime)}`,
      },
      {
        label: isPractical ? "Lab" : "Classroom",
        value: (item) => {
          const resource = resourceArray.find(
            (entry) => entry[isPractical ? "labId" : "classroomId"] === item[resourceField]
          );
          return resource
            ? (isPractical
              ? `${resource.labCode} - ${resource.labName}`
              : `${resource.roomNo} - ${resource.buildingName}`)
            : `Resource #${item[resourceField]}`;
        },
      },
    ];
  };

  const fields = getFields();
  const columns = getColumns();
  const canGenerate = tab === "weeklySchedules" || tab === "practicalSchedules";

  return (
    <div className="staff-container">
      <AdminSidebar />

      <main className="staff-main">
        <header className="staff-header">
          <h2 className="staff-header-title">Timetable Management</h2>
        </header>
        <section className="staff-content">
          <div className="staff-page-heading">
            <div>
              <h3>Assignments and schedules</h3>
              <p>Create recurring templates and generate dated sessions for each semester.</p>
            </div>
            <div className="timetable-actions">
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
              >
                <Plus size={16} />
                Add {TABS.find((item) => item.id === tab)?.label.replace(/s$/, "")}
              </button>
            </div>
          </div>

          <div className="timetable-tabs" role="tablist" aria-label="Timetable records">
            {TABS.map((item) => (
              <button
                key={item.id}
                type="button"
                role="tab"
                aria-selected={tab === item.id}
                className="timetable-tab"
                onClick={() => {
                  setTab(item.id);
                  setError("");
                  setMessage("");
                  setFormOpen(false);
                }}
              >
                {item.label}
              </button>
            ))}
          </div>

          {error && !formOpen && <div className="staff-error" role="alert">{error}</div>}
          {message && <div className="staff-message" role="status">{message}</div>}
          {canGenerate && (
            <p className="text-muted">
              Sessions use the date range of the semester linked to each assignment.
              {tab === "weeklySchedules"
                ? " Saving a lecture row generates its dated sessions; use Generate sessions to fill missing dates after changing semester dates."
                : " Saving a practical row generates its dated sessions; use Generate sessions to fill missing dates after changing semester dates."}
              {" "}For example, add Monday and Tuesday 9:00-11:00, then Thursday 11:00-12:00.
              Repeating generation skips dates that already exist.
            </p>
          )}

          <div className="staff-table-container">
            <table className="staff-table">
              <thead>
                <tr>
                  {columns.map((column) => <th key={column.label}>{column.label}</th>)}
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan={columns.length + 1} className="staff-center-text">Loading timetable data...</td></tr>
                ) : getItems().length === 0 ? (
                  <tr><td colSpan={columns.length + 1} className="staff-center-text">No records found.</td></tr>
                ) : getItems().map((item) => (
                  <tr key={item[getIdField()]}>
                    {columns.map((column) => (
                      <td key={column.label}>{column.value(item)}</td>
                    ))}
                    <td className="staff-action-cell">
                      {canGenerate && (
                        <button
                          type="button"
                          className="staff-refresh-button"
                          onClick={() => handleGenerate(item)}
                          title="Generate dated sessions"
                        >
                          Generate sessions
                        </button>
                      )}
                      <button
                        type="button"
                        className="staff-edit-button"
                        title="Edit record"
                        onClick={() => openEdit(item)}
                      >
                        <Pencil size={16} />
                      </button>
                      <button
                        type="button"
                        className="staff-delete-button"
                        title="Delete record"
                        onClick={() => handleDelete(item)}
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
              <h3>{editingItem ? "Edit" : "Add"} {TABS.find((item) => item.id === tab)?.label.replace(/s$/, "")}</h3>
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
              {fields.map((field) => (
                <div className="mb-3" key={field.name}>
                  <label className="staff-form-label" htmlFor={field.name}>
                    {field.label} *
                  </label>
                  <select
                    id={field.name}
                    className="staff-form-input"
                    name={field.name}
                    required
                    value={formData[field.name]}
                    onChange={(event) => setFormData((previous) => ({
                      ...previous,
                      [field.name]: event.target.value,
                    }))}
                  >
                    <option value="">Select {field.label.toLowerCase()}</option>
                    {field.options.map((option) => (
                      <option key={option.value} value={option.value}>
                        {option.label}
                      </option>
                    ))}
                  </select>
                </div>
              ))}
              {canGenerate && (
                <>
                  <div className="mb-3">
                    <label className="staff-form-label" htmlFor="startTime">Start time *</label>
                    <input
                      id="startTime"
                      className="staff-form-input"
                      type="time"
                      required
                      value={formData.startTime}
                      onChange={(event) => setFormData((previous) => ({
                        ...previous,
                        startTime: event.target.value,
                      }))}
                    />
                  </div>
                  <div className="mb-3">
                    <label className="staff-form-label" htmlFor="endTime">End time *</label>
                    <input
                      id="endTime"
                      className="staff-form-input"
                      type="time"
                      required
                      value={formData.endTime}
                      onChange={(event) => setFormData((previous) => ({
                        ...previous,
                        endTime: event.target.value,
                      }))}
                    />
                  </div>
                </>
              )}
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
                  disabled={saving || fields.some((field) => field.options.length === 0)}
                >
                  {saving ? "Saving..." : "Save"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default ScheduleManagement;
