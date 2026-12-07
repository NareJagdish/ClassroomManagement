import { useEffect, useState } from "react";

import {
  createBooking,
  getAllCourses,
  getAllPrograms,
  getAllProgramYears,
  getRoomAvailability,
} from "../../services/dashboardService";

const getErrorMessage = (error, fallback) =>
  error.response?.data?.message || error.message || fallback;

const getLocalDate = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
};

function BookingForm({ onCancel, onCreated }) {
  const [bookingDate, setBookingDate] = useState(getLocalDate);
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");
  const [selectedResource, setSelectedResource] = useState(null);
  const [courseId, setCourseId] = useState("");
  const [programYearId, setProgramYearId] = useState("");
  const [purpose, setPurpose] = useState("");
  const [options, setOptions] = useState({
    courses: [],
    programs: [],
    programYears: [],
  });
  const [loadingOptions, setLoadingOptions] = useState(true);
  const [availableResources, setAvailableResources] = useState([]);
  const [availabilityLoading, setAvailabilityLoading] = useState(false);
  const [availabilitySearched, setAvailabilitySearched] = useState(false);
  const [availabilityError, setAvailabilityError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const validTimeRange = Boolean(
    bookingDate && startTime && endTime && endTime > startTime
  );

  useEffect(() => {
    let active = true;

    Promise.resolve()
      .then(() => Promise.all([
        getAllCourses(),
        getAllPrograms(),
        getAllProgramYears(),
      ]))
      .then(([courses, programs, programYears]) => {
        if (active) {
          setOptions({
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

  useEffect(() => {
    if (!validTimeRange) {
      return undefined;
    }

    let active = true;
    const timeoutId = setTimeout(() => {
      setAvailabilityLoading(true);
      setAvailabilityError("");

      getRoomAvailability({
        date: bookingDate,
        startTime: `${startTime}:00`,
        endTime: `${endTime}:00`,
      })
        .then((response) => {
          if (active) {
            setAvailableResources(
              response.data.filter((resource) => resource.available)
            );
            setAvailabilitySearched(true);
          }
        })
        .catch((requestError) => {
          if (active) {
            setAvailableResources([]);
            setAvailabilitySearched(true);
            setAvailabilityError(getErrorMessage(
              requestError,
              "Unable to check resource availability."
            ));
          }
        })
        .finally(() => {
          if (active) {
            setAvailabilityLoading(false);
          }
        });
    }, 250);

    return () => {
      active = false;
      clearTimeout(timeoutId);
    };
  }, [bookingDate, endTime, startTime, validTimeRange]);

  const updateAvailabilityCriteria = (setter, value) => {
    setter(value);
    setSelectedResource(null);
    setAvailableResources([]);
    setAvailabilitySearched(false);
    setAvailabilityError("");
    setAvailabilityLoading(false);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");

    if (!validTimeRange) {
      setError("End time must be later than start time.");
      return;
    }

    if (!selectedResource) {
      setError("Select an available classroom or lab.");
      return;
    }

    setSubmitting(true);
    try {
      const isClassroom = selectedResource.resourceType === "CLASSROOM";
      await createBooking({
        classroomId: isClassroom ? selectedResource.resourceId : null,
        labId: isClassroom ? null : selectedResource.resourceId,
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
        <p>Choose a date and time to see available classrooms and labs.</p>
      </div>

      {error && <div className="teacher-alert error" role="alert">{error}</div>}

      <div className="teacher-form-grid teacher-availability-criteria">
        <label>
          Date
          <input
            type="date"
            required
            min={getLocalDate()}
            value={bookingDate}
            onChange={(event) =>
              updateAvailabilityCriteria(setBookingDate, event.target.value)}
          />
        </label>
        <label>
          Start time
          <input
            type="time"
            required
            value={startTime}
            onChange={(event) =>
              updateAvailabilityCriteria(setStartTime, event.target.value)}
          />
        </label>
        <label>
          End time
          <input
            type="time"
            required
            value={endTime}
            onChange={(event) =>
              updateAvailabilityCriteria(setEndTime, event.target.value)}
          />
        </label>
      </div>

      <section className="teacher-resource-selection" aria-live="polite">
        <h3>Available classrooms and labs</h3>
        {!bookingDate || !startTime || !endTime ? (
          <p>Enter a date, start time, and end time to check availability.</p>
        ) : endTime <= startTime ? (
          <p className="teacher-resource-message error">
            End time must be later than start time.
          </p>
        ) : availabilityLoading ? (
          <p className="teacher-resource-message">Checking availability…</p>
        ) : availabilityError ? (
          <p className="teacher-resource-message error" role="alert">
            {availabilityError}
          </p>
        ) : availabilitySearched && availableResources.length === 0 ? (
          <p className="teacher-resource-message">
            No classrooms or labs are available for this date and time.
          </p>
        ) : availabilitySearched ? (
          <div className="teacher-resource-options" role="group" aria-label="Select an available resource">
            {availableResources.map((resource) => {
              const resourceKey = `${resource.resourceType}-${resource.resourceId}`;
              const isSelected = selectedResource
                && `${selectedResource.resourceType}-${selectedResource.resourceId}` === resourceKey;

              return (
                <button
                  type="button"
                  className={`teacher-resource-option${isSelected ? " selected" : ""}`}
                  key={resourceKey}
                  aria-pressed={Boolean(isSelected)}
                  onClick={() => {
                    setSelectedResource(resource);
                    setError("");
                  }}
                >
                  <span className="teacher-resource-type">
                    {resource.resourceType === "CLASSROOM" ? "Classroom" : "Practical lab"}
                  </span>
                  <strong>{resource.name}</strong>
                  <small>{resource.buildingName}</small>
                </button>
              );
            })}
          </div>
        ) : (
          <p className="teacher-resource-message">Preparing availability check…</p>
        )}
      </section>

      {loadingOptions ? (
        <p className="teacher-form-loading">Loading booking details…</p>
      ) : (
        <>
          <div className="teacher-form-grid">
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

          {(options.courses.length === 0 || options.programYears.length === 0) && (
            <p className="teacher-form-note">
              Active subjects or study years are unavailable. Ask an administrator to add them before booking.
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
                || !selectedResource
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
