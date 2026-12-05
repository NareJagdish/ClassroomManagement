import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { LogOut, Search } from "lucide-react";

import { getRoomAvailability } from "../../services/dashboardService";

import "./AvailabilityDashboard.css";

const localDate = () => {
  const date = new Date();
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
};

const getErrorMessage = (error) =>
  error.response?.data?.message || error.message || "Unable to load availability.";

function AvailabilityDashboard() {
  const navigate = useNavigate();
  const user = JSON.parse(
    localStorage.getItem("user") ||
    sessionStorage.getItem("user") ||
    "{}"
  );
  const [date, setDate] = useState(localDate);
  const [startTime, setStartTime] = useState("09:00");
  const [endTime, setEndTime] = useState("10:00");
  const [resources, setResources] = useState([]);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSearch = async (event) => {
    event.preventDefault();
    setError("");

    if (endTime <= startTime) {
      setError("End time must be later than start time.");
      setSearched(false);
      return;
    }

    setLoading(true);
    try {
      const response = await getRoomAvailability({
        date,
        startTime: `${startTime}:00`,
        endTime: `${endTime}:00`,
      });
      setResources(response.data);
      setSearched(true);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
      setResources([]);
      setSearched(false);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    sessionStorage.removeItem("authToken");
    sessionStorage.removeItem("user");
    navigate("/login", { replace: true });
  };

  const availableCount = resources.filter((resource) => resource.available).length;

  return (
    <main className="availability-dashboard">
      <header className="availability-header">
        <div>
          <p className="availability-kicker">CLASSROOM MANAGEMENT</p>
          <h1>Room and lab availability</h1>
          <p>View free and occupied spaces for a selected date and time.</p>
        </div>
        <div className="availability-account">
          <span>{user.staffName || "Staff"} · {user.role || "NON_TEACHING"}</span>
          <button type="button" onClick={handleLogout}>
            <LogOut size={16} />
            Sign out
          </button>
        </div>
      </header>

      <section className="availability-panel">
        <form className="availability-search" onSubmit={handleSearch}>
          <label>
            Date
            <input
              type="date"
              required
              value={date}
              onChange={(event) => {
                setDate(event.target.value);
                setSearched(false);
              }}
            />
          </label>
          <label>
            From
            <input
              type="time"
              required
              value={startTime}
              onChange={(event) => {
                setStartTime(event.target.value);
                setSearched(false);
              }}
            />
          </label>
          <label>
            To
            <input
              type="time"
              required
              value={endTime}
              onChange={(event) => {
                setEndTime(event.target.value);
                setSearched(false);
              }}
            />
          </label>
          <button type="submit" disabled={loading}>
            <Search size={16} />
            {loading ? "Checking…" : "Check availability"}
          </button>
        </form>

        {error && <div className="availability-error" role="alert">{error}</div>}

        {searched && !error && (
          <>
            <div className="availability-summary">
              <strong>{availableCount} of {resources.length} spaces available</strong>
              <span>
                {date} · {startTime}–{endTime}
              </span>
            </div>

            {resources.length === 0 ? (
              <p className="availability-empty">
                No active classrooms or labs are configured.
              </p>
            ) : (
              <div className="availability-list">
                {resources.map((resource) => (
                  <article
                    className={`availability-resource ${resource.available ? "free" : "occupied"}`}
                    key={`${resource.resourceType}-${resource.resourceId}`}
                  >
                    <div className="availability-resource-icon">
                      {resource.resourceType === "CLASSROOM" ? "R" : "L"}
                    </div>
                    <div className="availability-resource-detail">
                      <strong>{resource.name}</strong>
                      <span>{resource.buildingName}</span>
                    </div>
                    <span className="availability-status">
                      {resource.available ? "Available" : "Occupied"}
                    </span>
                  </article>
                ))}
              </div>
            )}
          </>
        )}
      </section>
    </main>
  );
}

export default AvailabilityDashboard;
