import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft, ChevronRight, LogOut, RefreshCw } from "lucide-react";

import {
  getBookings,
  getClassSessions,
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

const startOfWeek = (date) => {
  const result = new Date(date);
  result.setHours(0, 0, 0, 0);
  result.setDate(result.getDate() - ((result.getDay() + 6) % 7));
  return result;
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

  const [weekStart, setWeekStart] = useState(() => startOfWeek(new Date()));
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busySession, setBusySession] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [refreshCount, setRefreshCount] = useState(0);
  const [showBookingForm, setShowBookingForm] = useState(false);

  const weekEnd = useMemo(() => {
    const date = new Date(weekStart);
    date.setDate(date.getDate() + 6);
    return date;
  }, [weekStart]);

  useEffect(() => {
    let active = true;
    const firstDate = formatDate(weekStart);
    const lastDate = formatDate(weekEnd);

    Promise.resolve()
      .then(() => Promise.all([
        getClassSessions(),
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
          firstDate,
          lastDate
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
  }, [refreshCount, weekEnd, weekStart]);

  const moveWeek = (amount) => {
    setLoading(true);
    setWeekStart((current) => {
      const next = new Date(current);
      next.setDate(next.getDate() + amount * 7);
      return next;
    });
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
    setShowBookingForm(false);
    setMessage("Booking created successfully.");
    setLoading(true);
    setRefreshCount((count) => count + 1);
  };

  const sessionsByDate = useMemo(() => {
    const grouped = new Map();
    sessions.forEach((session) => {
      if (!grouped.has(session.sessionDate)) {
        grouped.set(session.sessionDate, []);
      }
      grouped.get(session.sessionDate).push(session);
    });
    return grouped;
  }, [sessions]);

  const weekLabel = `${weekStart.toLocaleDateString()} – ${weekEnd.toLocaleDateString()}`;
  const today = formatDate(new Date());

  return (
    <main className="teacher-dashboard">
      <header className="teacher-header">
        <div>
          <p className="teacher-kicker">CLASSROOM MANAGEMENT</p>
          <h1>My weekly schedule</h1>
          <p className="teacher-welcome">
            Welcome, {currentUser.staffName || "Teacher"}
          </p>
        </div>
        <button className="teacher-logout" onClick={handleLogout}>
          <LogOut size={17} />
          Sign out
        </button>
      </header>

      <section className="teacher-schedule-panel" aria-label="Weekly schedule">
        <div className="teacher-week-controls">
          <div className="teacher-week-navigation">
            <button
              type="button"
              onClick={() => moveWeek(-1)}
              aria-label="Previous week"
            >
              <ChevronLeft size={18} />
            </button>
            <strong>{weekLabel}</strong>
            <button
              type="button"
              onClick={() => moveWeek(1)}
              aria-label="Next week"
            >
              <ChevronRight size={18} />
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
          <button
            type="button"
            className="teacher-new-booking"
            onClick={() => setShowBookingForm((visible) => !visible)}
          >
            {showBookingForm ? "Close booking form" : "Book a room or lab"}
          </button>
        </div>

        {error && <div className="teacher-alert error" role="alert">{error}</div>}
        {message && <div className="teacher-alert success" role="status">{message}</div>}
        {showBookingForm && (
          <BookingForm
            onCancel={() => setShowBookingForm(false)}
            onCreated={handleBookingCreated}
          />
        )}

        {loading ? (
          <p className="teacher-empty">Loading your schedule…</p>
        ) : sessions.length === 0 ? (
          <p className="teacher-empty">No lectures or practicals scheduled this week.</p>
        ) : (
          <div className="teacher-days">
            {Array.from(sessionsByDate.entries()).map(([date, daySessions]) => (
              <section className="teacher-day" key={date}>
                <h2>
                  {new Date(`${date}T00:00:00`).toLocaleDateString(undefined, {
                    weekday: "long",
                    month: "long",
                    day: "numeric",
                  })}
                  {date === today && <span className="teacher-today">Today</span>}
                </h2>
                <div className="teacher-session-list">
                  {daySessions.map((session) => {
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
                            {hasClassroom
                              ? `Classroom ${session.classroomId}`
                              : `Practical lab ${session.labId}`}
                          </p>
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
            ))}
          </div>
        )}
      </section>
    </main>
  );
}

export default TeacherDashboard;
