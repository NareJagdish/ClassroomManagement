import { useEffect, useState } from "react";

import {
  createBooking,
  getAllClassrooms,
  getAllCourses,
  getAllPracticalLabs,
  getAllPrograms,
  getAllProgramYears,
} from "../../services/dashboardService";

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

const getLocalDate = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
};

function BookingForm({ onCancel, onCreated }) {
  const [resourceType, setResourceType] = useState("classroom");
  const [resourceId, setResourceId] = useState("");
  const [bookingDate, setBookingDate] = useState(getLocalDate);
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");
  const [courseId, setCourseId] = useState("");
  const [programYearId, setProgramYearId] = useState("");
  const [purpose, setPurpose] = useState("");
  const [options, setOptions] = useState({
    classrooms: [],
    labs: [],
    courses: [],
    programs: [],
    programYears: [],
  });
  const [loadingOptions, setLoadingOptions] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    Promise.resolve()
      .then(() => Promise.all([
        getAllClassrooms(),
        getAllPracticalLabs(),
        getAllCourses(),
        getAllPrograms(),
        getAllProgramYears(),
      ]))
      .then(([classrooms, labs, courses, programs, programYears]) => {
        if (active) {
          setOptions({
            classrooms: classrooms.data.filter((item) => item.status === "ACTIVE"),
            labs: labs.data.filter((item) => item.status === "ACTIVE"),
            courses: courses.data.filter((item) => item.status === "ACTIVE"),
            programs: programs.data,
            programYears: programYears.data.filter((item) => item.status === "ACTIVE"),
          });
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(
            requestError,
            "Unable to load booking options."
          ));
        }
      })
      .finally(() => {
        if (active) {
          setLoadingOptions(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  const availableResources = resourceType === "classroom"
    ? options.classrooms
    : options.labs;

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");

    if (endTime <= startTime) {
      setError("End time must be later than start time.");
      return;
    }

    setSubmitting(true);
    try {
      await createBooking({
        classroomId: resourceType === "classroom" ? Number(resourceId) : null,
        labId: resourceType === "lab" ? Number(resourceId) : null,
        courseId: Number(courseId),
        programYearId: Number(programYearId),
        bookingDate,
        startTime: `${startTime}:00`,
        endTime: `${endTime}:00`,
        purpose: purpose.trim(),
      });
      onCreated();
    } catch (requestError) {
      setError(getErrorMessage(requestError, "Unable to complete booking."));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="teacher-booking-form" onSubmit={handleSubmit}>
      <div className="teacher-form-heading">
        <h2>Book a classroom or lab</h2>
        <p>Conflicts with scheduled sessions and active bookings are checked automatically.</p>
      </div>

      {error && <div className="teacher-alert error" role="alert">{error}</div>}

      {loadingOptions ? (
        <p className="teacher-form-loading">Loading booking options…</p>
      ) : (
        <>
          <div className="teacher-form-grid">
            <label>
              Resource type
              <select
                value={resourceType}
                onChange={(event) => {
                  setResourceType(event.target.value);
                  setResourceId("");
                }}
              >
                <option value="classroom">Classroom</option>
                <option value="lab">Practical lab</option>
              </select>
            </label>

            <label>
              Resource
              <select
                required
                value={resourceId}
                onChange={(event) => setResourceId(event.target.value)}
              >
                <option value="">Select a resource</option>
                {availableResources.map((resource) => (
                  <option
                    key={resource.classroomId || resource.labId}
                    value={resource.classroomId || resource.labId}
                  >
                    {resourceType === "classroom"
                      ? `${resource.roomNo} — ${resource.buildingName}`
                      : `${resource.labCode} — ${resource.labName}`}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Date
              <input
                type="date"
                required
                min={getLocalDate()}
                value={bookingDate}
                onChange={(event) => setBookingDate(event.target.value)}
              />
            </label>

            <label>
              Subject
              <select
                required
                value={courseId}
                onChange={(event) => setCourseId(event.target.value)}
              >
                <option value="">Select a subject</option>
                {options.courses.map((course) => (
                  <option key={course.courseId} value={course.courseId}>
                    {course.courseCode} — {course.courseName}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Study year
              <select
                required
                value={programYearId}
                onChange={(event) => setProgramYearId(event.target.value)}
              >
                <option value="">Select a study year</option>
                {options.programYears.map((year) => {
                  const program = options.programs.find(
                    (item) => item.programId === year.programId
                  );
                  return (
                    <option key={year.programYearId} value={year.programYearId}>
                      {program?.programName || `Stream #${year.programId}`} - {year.yearName}
                    </option>
                  );
                })}
              </select>
            </label>

            <div className="teacher-time-fields">
              <label>
                Start time
                <input
                  type="time"
                  required
                  value={startTime}
                  onChange={(event) => setStartTime(event.target.value)}
                />
              </label>
              <label>
                End time
                <input
                  type="time"
                  required
                  value={endTime}
                  onChange={(event) => setEndTime(event.target.value)}
                />
              </label>
            </div>

            <label className="teacher-purpose-field">
              Purpose
              <input
                type="text"
                maxLength={255}
                value={purpose}
                onChange={(event) => setPurpose(event.target.value)}
                placeholder="Optional"
              />
            </label>
          </div>

          {(availableResources.length === 0
            || options.courses.length === 0
            || options.programYears.length === 0) && (
            <p className="teacher-form-note">
              Some active master data is unavailable. Ask an administrator to add it before booking.
            </p>
          )}

          <div className="teacher-form-actions">
            <button type="button" className="teacher-form-cancel" onClick={onCancel}>
              Cancel
            </button>
            <button
              type="submit"
              className="teacher-form-submit"
              disabled={submitting
                || !availableResources.length
                || !options.courses.length
                || !options.programYears.length}
            >
              {submitting ? "Booking…" : "Confirm booking"}
            </button>
          </div>
        </>
      )}
    </form>
  );
}

export default BookingForm;
