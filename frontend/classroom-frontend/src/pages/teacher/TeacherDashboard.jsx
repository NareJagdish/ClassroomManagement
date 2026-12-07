import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  BookOpen,
  ChevronLeft,
  ChevronRight,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  RefreshCw,
} from "lucide-react";

import {
  getBookings,
  getTeacherLectures,
  getPracticalSessions,
  releaseBooking,
  releaseClassSession,
  releasePracticalSession,
} from "../../services/dashboardService";
import BookingForm from "./BookingForm";

import "./TeacherDashboard.css";

const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const getErrorMessage = (error) =>
  error.response?.data?.message || error.message || "Unable to complete the request.";

const normalizeSessions = (
  classResponse,
  practicalResponse,
  bookingResponse,
  firstDate,
  lastDate
) => {
  const lectures = classResponse.data.map((session) => ({
    ...session,
    kind: "lecture",
    key: `lecture-${session.sessionId}`,
  }));
  const practicals = practicalResponse.data.map((session) => ({
    ...session,
    kind: "practical",
    key: `practical-${session.practicalSessionId}`,
  }));
  const bookings = bookingResponse.data.map((booking) => ({
    ...booking,
    sessionDate: booking.bookingDate,
    kind: "booking",
    key: `booking-${booking.bookingId}`,
  }));

  return [...lectures, ...practicals, ...bookings]
    .filter((session) =>
      session.sessionDate >= firstDate
      && session.sessionDate <= lastDate)
    .sort((left, right) =>
      `${left.sessionDate}T${left.startTime}`
        .localeCompare(`${right.sessionDate}T${right.startTime}`));
};

function TeacherDashboard() {
  const navigate = useNavigate();
  const currentUser = JSON.parse(
    localStorage.getItem("user") ||
    sessionStorage.getItem("user") ||
    "{}"
  );

  const [selectedDate, setSelectedDate] = useState(() => formatDate(new Date()));
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busySession, setBusySession] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [refreshCount, setRefreshCount] = useState(0);
  const [activeSection, setActiveSection] = useState("dashboard");

  useEffect(() => {
    if (activeSection !== "dashboard") {
      return undefined;
    }

    let active = true;

    Promise.resolve()
      .then(() => Promise.all([
        getTeacherLectures(selectedDate),
        getPracticalSessions(),
        getBookings(),
      ]))
      .then(([classResponse, practicalResponse, bookingResponse]) => {
        if (!active) {
          return;
        }
        setError("");
        setSessions(normalizeSessions(
          classResponse,
          practicalResponse,
          bookingResponse,
          selectedDate,
          selectedDate
        ));
      })
      .catch((requestError) => {
        if (active) {
          setError(getErrorMessage(requestError));
          setSessions([]);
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
  }, [activeSection, refreshCount, selectedDate]);

  const moveDay = (amount) => {
    setLoading(true);
    const nextDate = new Date(`${selectedDate}T00:00:00`);
    nextDate.setDate(nextDate.getDate() + amount);
    setSelectedDate(formatDate(nextDate));
    setMessage("");
  };

  const handleRelease = async (session) => {
    const key = session.key;
    setBusySession(key);
    setError("");
    setMessage("");

    try {
      if (session.kind === "lecture") {
        await releaseClassSession(session.sessionId);
      } else if (session.kind === "practical") {
        await releasePracticalSession(session.practicalSessionId);
      } else {
        await releaseBooking(session.bookingId);
      }
      setMessage(session.kind === "booking"
        ? "Booking released. The room or lab is now available."
        : "Session released. Its template remains unchanged.");
      setLoading(true);
      setRefreshCount((count) => count + 1);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setBusySession("");
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  const handleRefresh = () => {
    setLoading(true);
    setRefreshCount((count) => count + 1);
  };

  const handleBookingCreated = () => {
    setActiveSection("dashboard");
    setMessage("Booking created successfully.");
    setLoading(true);
    setRefreshCount((count) => count + 1);
  };

  const selectSection = (section) => {
    if (section === activeSection) {
      return;
    }

    setActiveSection(section);
    setError("");
    setMessage("");
    if (section === "dashboard") {
      setLoading(true);
    }
  };

  const dateLabel = new Date(`${selectedDate}T00:00:00`).toLocaleDateString(
    undefined,
    { weekday: "long", year: "numeric", month: "long", day: "numeric" }
  );
  const today = formatDate(new Date());

  return (
    <div className="teacher-app">
      <header className="teacher-app-header">
        <div className="teacher-brand">
          <GraduationCap size={26} />
          <div>
            <strong>CLASSROOM</strong>
            <span>STAFF PORTAL</span>
          </div>
        </div>
        <div className="teacher-account">
          <span>
            {currentUser.staffName || "Teacher"}
            <small>{currentUser.employeeCode || currentUser.role || "Staff"}</small>
          </span>
          <button type="button" className="teacher-logout" onClick={handleLogout}>
          <LogOut size={17} />
          Sign out
          </button>
        </div>
      </header>

      <div className="teacher-app-layout">
        <aside className="teacher-sidebar">
          <p className="teacher-sidebar-label">WORKSPACE</p>
          <nav aria-label="Staff navigation">
            <button
              type="button"
              className={`teacher-sidebar-link${activeSection === "dashboard" ? " active" : ""}`}
              aria-current={activeSection === "dashboard" ? "page" : undefined}
              onClick={() => selectSection("dashboard")}
            >
              <LayoutDashboard size={18} />
              <span>Dashboard</span>
            </button>
            <button
              type="button"
              className={`teacher-sidebar-link${activeSection === "booking" ? " active" : ""}`}
              aria-current={activeSection === "booking" ? "page" : undefined}
              onClick={() => selectSection("booking")}
            >
              <BookOpen size={18} />
              <span>Booking</span>
            </button>
          </nav>
        </aside>

        <main className="teacher-dashboard">
          <header className="teacher-header">
            <div>
              <p className="teacher-kicker">STAFF WORKSPACE</p>
              <h1>{activeSection === "booking" ? "Booking" : "My schedule"}</h1>
              <p className="teacher-welcome">
                Welcome, {currentUser.staffName || "Teacher"}
              </p>
            </div>
          </header>

          {error && <div className="teacher-alert error" role="alert">{error}</div>}
          {message && <div className="teacher-alert success" role="status">{message}</div>}

          {activeSection === "booking" ? (
            <section className="teacher-schedule-panel" aria-label="Create a booking">
              <BookingForm
                onCancel={() => selectSection("dashboard")}
                onCreated={handleBookingCreated}
              />
            </section>
          ) : (
            <section className="teacher-schedule-panel" aria-label="Daily schedule">
              <div className="teacher-week-controls">
                <div className="teacher-week-navigation">
                  <button
                    type="button"
                    onClick={() => moveDay(-1)}
                    aria-label="Previous day"
                  >
                    <ChevronLeft size={18} />
                  </button>
                  <input
                    type="date"
                    value={selectedDate}
                    onChange={(event) => {
                      if (!event.target.value) return;
                      setSelectedDate(event.target.value);
                      setLoading(true);
                      setMessage("");
                    }}
                    aria-label="Select schedule date"
                  />
                  <button
                    type="button"
                    onClick={() => moveDay(1)}
                    aria-label="Next day"
                  >
                    <ChevronRight size={18} />
                  </button>
                  <button
                    type="button"
                    className="teacher-today-button"
                    onClick={() => {
                      setSelectedDate(today);
                      setLoading(true);
                      setMessage("");
                    }}
                    disabled={selectedDate === today}
                  >
                    Today
                  </button>
                </div>
                <button
                  className="teacher-refresh"
                  type="button"
                  onClick={handleRefresh}
                  disabled={loading}
                >
                  <RefreshCw size={16} />
                  Refresh
                </button>
              </div>

              {loading ? (
                <p className="teacher-empty">Loading your schedule…</p>
              ) : sessions.length === 0 ? (
                <p className="teacher-empty">No schedule found for {dateLabel}.</p>
              ) : (
                <div className="teacher-days">
                  <section className="teacher-day" key={selectedDate}>
                    <h2>
                      {dateLabel}
                      {selectedDate === today && <span className="teacher-today">Today</span>}
                    </h2>
                    <div className="teacher-session-list">
                      {sessions.map((session) => {
                        const isLecture = session.kind === "lecture";
                        const isPractical = session.kind === "practical";
                        const isBooking = session.kind === "booking";
                        const id = isLecture
                          ? session.sessionId
                          : isPractical
                            ? session.practicalSessionId
                            : session.bookingId;
                        const hasClassroom = isLecture
                          || (isBooking && session.classroomId != null);
                        const startAt = new Date(
                          `${session.sessionDate}T${session.startTime}`
                        );
                        const canRelease = (
                          session.status === "SCHEDULED"
                          || (isBooking && (
                            session.status === "CONFIRMED"
                            || session.status === "PENDING"
                          ))
                        ) && startAt > new Date();
                        const isBusy = busySession === session.key;

                        return (
                          <article className="teacher-session" key={session.key}>
                            <div className="teacher-session-time">
                              <strong>{session.startTime.slice(0, 5)}</strong>
                              <span>{session.endTime.slice(0, 5)}</span>
                            </div>
                            <div className="teacher-session-details">
                              <div className="teacher-session-title">
                                <strong>
                                  {isBooking
                                    ? "Booking"
                                    : isLecture ? "Lecture" : "Practical"}
                                </strong>
                                <span className={`teacher-status ${session.status?.toLowerCase()}`}>
                                  {session.status}
                                </span>
                              </div>
                              <p>
                                {isLecture
                                  ? `Classroom ${session.roomNo}, ${session.buildingName}, Floor ${session.floorNo}`
                                  : hasClassroom
                                    ? `Classroom ${session.classroomId}`
                                    : `Practical lab ${session.labId}`}
                              </p>
                              {isLecture && (
                                <p className="teacher-session-context">
                                  {session.courseName} ({session.courseCode}) · {session.streamName}
                                  {" - "}{session.studyYearName}
                                </p>
                              )}
                              <small>
                                {isLecture
                                  ? `Schedule #${session.scheduleId}`
                                  : isPractical
                                    ? `Practical schedule #${session.practicalScheduleId}`
                                    : "Personal booking"}
                              </small>
                            </div>
                            {canRelease && (
                              <button
                                type="button"
                                className="teacher-release"
                                onClick={() => handleRelease(session)}
                                disabled={isBusy}
                                aria-label={`Release ${isLecture ? "lecture" : "practical"} ${id}`}
                              >
                                {isBusy ? "Releasing…" : "Release"}
                              </button>
                            )}
                          </article>
                        );
                      })}
                    </div>
                  </section>
                </div>
              )}
            </section>
          )}
        </main>
      </div>
    </div>
  );
}

export default TeacherDashboard;
