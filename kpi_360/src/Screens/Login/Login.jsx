import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import loginWalpaper from '../../Assets/loginwalpaper.jpeg';
import AlertBox from '../../Components/Alertbox/Alertbox';
import api from "../../Components/api"; // use our axios instance
import { baseUrl, companyLogin } from '../../Components/StringConstants/CommonScript';
import "./Login.css";

const Login = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ email: "", password: "" });
  const [errors, setErrors] = useState({});
  const [isLoading, setIsLoading] = useState(false);
  const [alert, setAlert] = useState({ show: false, title: "", message: "" });

  // Handle input changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    const sanitizedValue = value.replace(/[<>"'&]/g, "");
    setFormData({ ...formData, [name]: sanitizedValue });
  };

  // Validate form
  const validate = () => {
    let newErrors = {};
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!formData.email) newErrors.email = "Email is required";
    else if (!emailRegex.test(formData.email)) newErrors.email = "Invalid email format";
    if (!formData.password) newErrors.password = "Password is required";
    else if (formData.password.length < 6) newErrors.password = "Password must be at least 6 characters";
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  // Handle form submit
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    setIsLoading(true);

    try {
      const apiUrl = `${baseUrl}${companyLogin}`;
      const deviceInfo = navigator.userAgent || "Chrome/120.0.0.0";

      const res = await api.post(apiUrl, {
        email: formData.email,
        password: formData.password,
        deviceInfo,
      });

      const { empId, companyId, empName, companyName, roles, message, accessToken, email, status, refreshToken } = res.data;

      // Save session details
      sessionStorage.setItem("empId", empId);
      sessionStorage.setItem("companyId", companyId);
      sessionStorage.setItem("empName", empName);
      sessionStorage.setItem("companyName", companyName);
      sessionStorage.setItem("roles", JSON.stringify(roles));
      sessionStorage.setItem("accessToken", accessToken);
      sessionStorage.setItem("refreshToken", refreshToken);
      sessionStorage.setItem("email", email);

      setAlert({
        show: true,
        title: "Login Successful",
        message: "You have successfully logged in! Redirecting to home...",
      });
      setFormData({ email: "", password: "" });
    } catch (err) {
      setAlert({
        show: true,
        title: "Login Failed",
        message: "Invalid credentials. Please check your email and password.",
      });
      console.error("Login Error:", err.response?.data || err.message);
    } finally {
      setIsLoading(false);
    }
  };

  const handleAlertClose = () => {
    setAlert({ show: false, title: "", message: "" });
    if (alert.title === "Login Successful") {
      navigate("/home");
    }
  };

  useEffect(() => {
    return () => setAlert({ show: false, title: "", message: "" });
  }, []);

  return (
    <div className="kpi-360-login-container">
      {alert.show && <AlertBox title={alert.title} message={alert.message} onClose={handleAlertClose} />}

      <div className="kpi-360-login-left">
        <img src={loginWalpaper} alt="Background" className="kpi-360-login-bg" />
      </div>

      <div className="kpi-360-login-right">
        <h2 className="kpi-360-login-title">Welcome back!</h2>
        <p className="kpi-360-login-subtitle">Employee and Company Login</p>

        <form onSubmit={handleSubmit} className="kpi-360-login-form">
          {/* Email */}
          <div className="kpi-360-login-group">
            <label htmlFor="email" className="kpi-360-login-label">Email address</label>
            <input
              type="email"
              id="email"
              name="email"
              placeholder="Email address"
              value={formData.email}
              onChange={handleChange}
              className="kpi-360-login-input"
              aria-invalid={!!errors.email}
            />
            {errors.email && <span className="kpi-360-login-error">{errors.email}</span>}
          </div>

          {/* Password */}
          <div className="kpi-360-login-group">
            <label htmlFor="password" className="kpi-360-login-label">Password</label>
            <input
              type="password"
              id="password"
              name="password"
              placeholder="Password"
              value={formData.password}
              onChange={handleChange}
              className="kpi-360-login-input"
              aria-invalid={!!errors.password}
            />
            {errors.password && <span className="kpi-360-login-error">{errors.password}</span>}
          </div>

          <div className="kpi-360-login-options">
            {/* <label className="kpi-360-login-checkbox">
              <input type="checkbox" /> Remember me
            </label> */}
            <a href="/forgot-password" className="kpi-360-login-forgot">Forgot password?</a>
          </div>

          <button type="submit" className="kpi-360-login-btn" disabled={isLoading}>
            {isLoading ? "Signing in..." : "SIGN IN"}
          </button>
        </form>

        <p className="kpi-360-login-register">
          Don't have an account? <Link to="/register">Register here</Link>
        </p>
      </div>
    </div>
  );
};

export default Login;
