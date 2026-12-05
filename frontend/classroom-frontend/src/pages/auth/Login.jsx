
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import {
  GraduationCap,
  Mail,
  Lock,
  Eye,
  EyeOff,
  ArrowRight,
  ShieldCheck,
} from "lucide-react";

import { loginUser } from "../../services/authService";

function Login() {
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // Handle login
  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");

    if (!email.trim() || !password) {
      setError("Please enter your email and password.");
      return;
    }

    try {
      setLoading(true);

      // Send login request
      const response = await loginUser({
        email: email.trim(),
        password: password,
      });

      const data = response.data;

      // Check JWT token
      if (!data || !data.token) {
        setError("Authentication token was not received.");
        return;
      }

      // Prepare user information
      const user = {
        staffId: data.staffId,
        employeeCode: data.employeeCode,
        staffName: data.staffName,
        email: data.email,
        role: data.role,
        status: data.status,
      };

      // Clear previous login information
      localStorage.removeItem("authToken");
      localStorage.removeItem("user");

      sessionStorage.removeItem("authToken");
      sessionStorage.removeItem("user");

      // Store token according to Remember Me
      const storage = rememberMe ? localStorage : sessionStorage;

      storage.setItem("authToken", data.token);
      storage.setItem("user", JSON.stringify(user));

      if (data.status !== "ACTIVE") {
        navigate("/inactive", { replace: true });
        return;
      }

      // Navigate after successful login
      const destination = data.role === "ADMIN"
        ? "/dashboard"
        : data.role === "TEACHING"
          ? "/teacher-dashboard"
          : data.role === "NON_TEACHING"
            ? "/availability"
            : "/access-denied";
      navigate(destination, { replace: true });

    } catch (err) {
      console.error("Login error:", err);

      if (err.response) {
        setError(
          err.response.data?.message ||
          "Invalid email or password."
        );
      } else if (err.request) {
        setError(
          "Cannot connect to the server. Please check whether Spring Boot is running."
        );
      } else {
        setError(
          err.message || "Something went wrong. Please try again."
        );
      }

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">

      {/* Left Section */}
      <div className="login-left">

        <div className="brand">
          <div className="brand-icon">
            <GraduationCap size={30} />
          </div>

          <div>
            <h2>CLASSROOM</h2>
            <span>MANAGEMENT SYSTEM</span>
          </div>
        </div>

        <div className="welcome-content">

          <span className="welcome-tag">
            UNIVERSITY MANAGEMENT PORTAL
          </span>

          <h1>
            Manage your
            <br />
            campus <span>smarter.</span>
          </h1>

          <p>
            One platform to manage classrooms, academic
            schedules, teaching staff, and practical labs.
          </p>

          <div className="feature-list">
            <div>
              <ShieldCheck size={19} />
              Secure staff access
            </div>

            <div>
              <ShieldCheck size={19} />
              Smart timetable management
            </div>

            <div>
              <ShieldCheck size={19} />
              Centralized academic operations
            </div>
          </div>

        </div>

        <div className="left-footer">
          © 2026 Classroom Management System
        </div>

      </div>

      {/* Right Section */}
      <div className="login-right">

        <div className="login-card">

          <div className="mobile-brand">
            <GraduationCap size={34} />
            <span>CLASSROOM MANAGEMENT</span>
          </div>

          <div className="login-heading">

            <span className="login-label">
              WELCOME BACK
            </span>

            <h2>Sign in to your account</h2>

            <p>
              Enter your credentials to continue.
            </p>

          </div>

          <form onSubmit={handleLogin}>

            {/* Email */}
            <div className="form-group">

              <label htmlFor="email">
                Email address
              </label>

              <div className="input-wrapper">

                <Mail size={19} />

                <input
                  id="email"
                  type="email"
                  placeholder="name@university.edu"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="username"
                  required
                />

              </div>

            </div>

            {/* Password */}
            <div className="form-group">

              <label htmlFor="password">
                Password
              </label>

              <div className="input-wrapper">

                <Lock size={19} />

                <input
                  id="password"
                  type={showPassword ? "text" : "password"}
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />

                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-label={
                    showPassword
                      ? "Hide password"
                      : "Show password"
                  }
                >
                  {showPassword
                    ? <EyeOff size={19} />
                    : <Eye size={19} />}
                </button>

              </div>

            </div>

            {/* Remember Me */}
            <div className="login-options">

              <label className="remember-option">

                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) =>
                    setRememberMe(e.target.checked)
                  }
                />

                Remember me

              </label>

              <Link to="/forgot-password">
                Forgot password?
              </Link>

            </div>

            {/* Error Message */}
            {error && (
              <div
                className="error-message"
                role="alert"
              >
                {error}
              </div>
            )}

            {/* Login Button */}
            <button
              className="login-button"
              type="submit"
              disabled={loading}
            >

              {loading ? "Signing in..." : "Sign In"}

              {!loading && (
                <ArrowRight size={19} />
              )}

            </button>

          </form>

          {/* Security Information */}
          <div className="security-note">

            <ShieldCheck size={17} />

            Secure access for authorized staff and administrators

          </div>

          <div className="registration-login-link">
            New staff member? <Link to="/register">Register an account</Link>
          </div>

        </div>

      </div>

    </div>
  );
}

export default Login;
