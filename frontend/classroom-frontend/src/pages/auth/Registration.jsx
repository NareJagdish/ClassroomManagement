import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowRight, GraduationCap, Lock, Mail, Phone, User } from "lucide-react";

import {
  getRegistrationDepartments,
  registerStaff,
} from "../../services/authService";

function Registration() {
  const navigate = useNavigate();
  const [departments, setDepartments] = useState([]);
  const [loadingDepartments, setLoadingDepartments] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [formData, setFormData] = useState({
    staffName: "",
    email: "",
    phone: "",
    password: "",
    role: "TEACHING",
    departmentId: "",
  });
  const activeDepartments = departments.filter(
    (department) => department.status === "ACTIVE"
  );

  useEffect(() => {
    let active = true;
    getRegistrationDepartments()
      .then((response) => {
        if (active) setDepartments(response.data || []);
      })
      .catch((requestError) => {
        if (active) {
          setError(
            requestError.response?.data?.message
            || "Unable to load departments. Please try again later."
          );
        }
      })
      .finally(() => {
        if (active) setLoadingDepartments(false);
      });

    return () => {
      active = false;
    };
  }, []);

  const updateField = (event) => {
    const { name, value } = event.target;
    setFormData((previous) => ({ ...previous, [name]: value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setSuccess("");

    if (formData.password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    setSubmitting(true);
    try {
      await registerStaff({
        ...formData,
        staffName: formData.staffName.trim(),
        email: formData.email.trim(),
        departmentId: Number(formData.departmentId),
      });
      setSuccess(
        "Registration submitted. Your account is NON_ACTIVE until an administrator activates it."
      );
      setFormData({
        staffName: "",
        email: "",
        phone: "",
        password: "",
        role: "TEACHING",
        departmentId: "",
      });
    } catch (requestError) {
      setError(
        requestError.response?.data?.message
        || "Unable to register. Check your details and try again."
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-left">
        <div className="brand">
          <div className="brand-icon"><GraduationCap size={30} /></div>
          <div>
            <h2>CLASSROOM</h2>
            <span>MANAGEMENT SYSTEM</span>
          </div>
        </div>
        <div className="welcome-content">
          <span className="welcome-tag">STAFF REGISTRATION</span>
          <h1>Join your<br />campus <span>workspace.</span></h1>
          <p>Register your staff account to access classroom and timetable services after administrator activation.</p>
        </div>
        <div className="left-footer">© 2026 Classroom Management System</div>
      </div>

      <div className="login-right">
        <div className="login-card">
          <div className="mobile-brand">
            <GraduationCap size={34} />
            <span>CLASSROOM MANAGEMENT</span>
          </div>
          <div className="login-heading">
            <span className="login-label">CREATE STAFF ACCOUNT</span>
            <h2>Staff registration</h2>
            <p>New accounts remain inactive until approved by an administrator.</p>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="staffName">Full name</label>
              <div className="input-wrapper">
                <User size={19} />
                <input
                  id="staffName"
                  name="staffName"
                  value={formData.staffName}
                  onChange={updateField}
                  maxLength={100}
                  autoComplete="name"
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="email">Email address</label>
              <div className="input-wrapper">
                <Mail size={19} />
                <input
                  id="email"
                  name="email"
                  type="email"
                  value={formData.email}
                  onChange={updateField}
                  maxLength={150}
                  autoComplete="email"
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="phone">Phone number</label>
              <div className="input-wrapper">
                <Phone size={19} />
                <input
                  id="phone"
                  name="phone"
                  type="tel"
                  inputMode="numeric"
                  pattern="[0-9]{10}"
                  title="Enter exactly 10 digits."
                  value={formData.phone}
                  onChange={updateField}
                  autoComplete="tel"
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="password">Password (minimum 8 characters)</label>
              <div className="input-wrapper">
                <Lock size={19} />
                <input
                  id="password"
                  name="password"
                  type="password"
                  minLength={8}
                  maxLength={100}
                  value={formData.password}
                  onChange={updateField}
                  autoComplete="new-password"
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="role">Staff role</label>
              <select
                id="role"
                name="role"
                value={formData.role}
                onChange={updateField}
                required
              >
                <option value="TEACHING">Teaching</option>
                <option value="NON_TEACHING">Non-teaching</option>
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="departmentId">Department</label>
              <select
                id="departmentId"
                name="departmentId"
                value={formData.departmentId}
                onChange={updateField}
                required
              >
                <option value="">
                  {loadingDepartments ? "Loading departments..." : "Select department"}
                </option>
                {activeDepartments.map((department) => (
                  <option
                    key={department.departmentId}
                    value={department.departmentId}
                  >
                    {department.departmentName}
                  </option>
                ))}
              </select>
              {!loadingDepartments && activeDepartments.length === 0 && (
                <p className="registration-help">
                  No active departments are available. Please contact an administrator.
                </p>
              )}
            </div>

            {error && <div className="error-message" role="alert">{error}</div>}
            {success && <div className="registration-success" role="status">{success}</div>}

            <button
              className="login-button"
              type="submit"
              disabled={submitting || loadingDepartments || activeDepartments.length === 0}
            >
              {submitting ? "Registering..." : "Register"}
              {!submitting && <ArrowRight size={19} />}
            </button>
          </form>

          <div className="registration-login-link">
            Already registered? <Link to="/login">Sign in</Link>
            {success && (
              <button type="button" onClick={() => navigate("/login")}>
                Go to sign in
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default Registration;
