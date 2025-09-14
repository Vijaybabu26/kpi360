import axios from "axios";
import ct from "countries-and-timezones";
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import RegisterWalpaper from '../../Assets/registerScreenWalpaper.webp';
import AlertBox from '../../Components/Alertbox/Alertbox'; // Import AlertBox component
import { baseUrl, registerCompany } from '../../Components/StringConstants/CommonScript';
import "./Register.css";

const Register = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    companyName: "",
    companyDomain: "",
    companyindustry: "",
    companyLogo: null,
    companyLogoPreview: null, // Added for logo preview
    companytimezone: "",
    companycountry: "",
    companysubscriptionPlan: "FREE",
    empName: "",
    empemail: "",
    emppasswordHash: "",
    confirmPassword: "",
    empphone: "",
    empType: "FULL_TIME",
    emplocale: "en_US",
  });
  const [errors, setErrors] = useState({});
  const [isLoading, setIsLoading] = useState(false);
  const [countries, setCountries] = useState([]);
  const [timezones, setTimezones] = useState([]);
  const [isCountryLoading, setIsCountryLoading] = useState(false);
  const [countryError, setCountryError] = useState("");
  const [alert, setAlert] = useState({ show: false, title: "", message: "" }); // State for AlertBox

  // Fetch countries on component mount
  useEffect(() => {
    const fetchCountries = async () => {
      setIsCountryLoading(true);
      try {
        const res = await axios.get("https://restcountries.com/v3.1/all?fields=name,cca2");
        const sortedCountries = res.data
          .map(country => ({ code: country.cca2, name: country.name.common }))
          .sort((a, b) => a.name.localeCompare(b.name));
        setCountries(sortedCountries);
        setFormData(prev => ({
          ...prev,
          companycountry: sortedCountries[0]?.name || "United States",
        }));
      } catch (err) {
        setCountryError("Failed to load countries. Using default options.");
        setCountries([{ code: "US", name: "United States" }, { code: "GB", name: "United Kingdom" }]);
      } finally {
        setIsCountryLoading(false);
      }
    };
    fetchCountries();
  }, []);

  // Update timezones when country changes
  useEffect(() => {
    if (formData.companycountry) {
      const countryCode = countries.find(c => c.name === formData.companycountry)?.code;
      if (countryCode) {
        const tzData = ct.getTimezonesForCountry(countryCode) || [];
        const tzList = tzData.map(tz => ({
          name: tz.name,
          utcOffsetStr: tz.utcOffsetStr,
        }));
        setTimezones(tzList.length ? tzList : [{ name: "America/New_York", utcOffsetStr: "-05:00" }]);
        setFormData(prev => ({
          ...prev,
          companytimezone: tzList[0]?.name || "America/New_York",
        }));
      }
    }
  }, [formData.companycountry, countries]);

  // Handle text changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    const sanitizedValue = value.replace(/[<>"'&]/g, "");
    setFormData({ ...formData, [name]: sanitizedValue });
  };

  // // Handle logo upload
  // const handleLogoUpload = (e) => {
  //   const file = e.target.files[0];
  //   if (file) {
  //     if (file.size > 5 * 1024 * 1024) {
  //       setErrors({ ...errors, companyLogo: "File size must be less than 5MB" });
  //       return;
  //     }
  //     const reader = new FileReader();
  //     reader.onloadend = () => {
  //       setFormData({
  //         ...formData,
  //         companyLogo: reader.result.split(",")[1], // Base64 data for submission
  //         companyLogoPreview: reader.result, // Full data URL for preview
  //       });
  //       setErrors({ ...errors, companyLogo: "" });
  //     };
  //     reader.readAsDataURL(file);
  //   }
  // };

  // Validate form inputs
  const validate = () => {
    let newErrors = {};
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!formData.companyName) newErrors.companyName = "Company name is required";
    if (!formData.companyDomain) newErrors.companyDomain = "Company domain is required";
    if (!formData.companycountry) newErrors.companycountry = "Country is required";
    if (!formData.companytimezone) newErrors.companytimezone = "Timezone is required";
    if (!formData.empName) newErrors.empName = "Admin name is required";
    if (!formData.empemail) newErrors.empemail = "Email is required";
    else if (!emailRegex.test(formData.empemail)) newErrors.empemail = "Invalid email format";
    if (!formData.emppasswordHash) newErrors.emppasswordHash = "Password is required";
    else if (formData.emppasswordHash.length < 6) newErrors.emppasswordHash = "Password must be at least 6 characters";
    if (!formData.confirmPassword) newErrors.confirmPassword = "Confirm password is required";
    else if (formData.emppasswordHash !== formData.confirmPassword) newErrors.confirmPassword = "Passwords do not match";
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  // Handle submit
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    setIsLoading(true);
    const payload = {
      company: {
        companyName: formData.companyName,
        companyDomain: formData.companyDomain,
        companyindustry: formData.companyindustry,
        // companyLogo: null,
        companytimezone: formData.companytimezone,
        companycountry: formData.companycountry,
        companysubscriptionPlan: formData.companysubscriptionPlan,
      },
      adminEmployee: {
        empName: formData.empName,
        empemail: formData.empemail,
        emppasswordHash: formData.emppasswordHash,
        empphone: formData.empphone,
        empType: formData.empType,
        emplocale: formData.emplocale,
      },
    };

    try {
      const apiUrl = `${baseUrl}${registerCompany}`;
      const res = await axios.post(apiUrl, payload, {
        headers: { "Content-Type": "application/json" },
      });
      setAlert({
        show: true,
        title: "Registration Successful",
        message: "Your company account has been created successfully! You will be redirected to the login page.",
      });
      setFormData({
        companyName: "",
        companyDomain: "",
        companyindustry: "",
        companyLogo: null,
        companyLogoPreview: null,
        companytimezone: "",
        companycountry: "",
        companysubscriptionPlan: "FREE",
        empName: "",
        empemail: "",
        emppasswordHash: "",
        confirmPassword: "",
        empphone: "",
        empType: "FULL_TIME",
        emplocale: "en_US",
      });
      console.log("Register Response:", res.data);
    } catch (err) {
      setAlert({
        show: true,
        title: "Registration Failed",
        message: "Failed to register. Please check your details and try again.",
      });
      console.error("Register Error:", err.response?.data || err.message);
    } finally {
      setIsLoading(false);
    }
  };

  // Handle alert close
  const handleAlertClose = () => {
    setAlert({ show: false, title: "", message: "" });
    if (alert.title === "Registration Successful") {
      navigate("/");
    }
  };

  // Clear message on component unmount
  useEffect(() => {
    return () => setAlert({ show: false, title: "", message: "" });
  }, []);

  return (
    <div className="kpi-360-register-container" role="main" aria-labelledby="register-title">
      {alert.show && (
        <AlertBox
          title={alert.title}
          message={alert.message}
          onClose={handleAlertClose}
        />
      )}
      <div className="kpi-360-register-left" aria-hidden="true">
        <img
          src={RegisterWalpaper}
          alt="Decorative background"
          className="kpi-360-register-bg"
        />
      </div>

      <div className="kpi-360-register-right">
        <h2 id="register-title" className="kpi-360-register-title">
          Create a Company Account
        </h2>
        <p className="kpi-360-register-subtitle">
          Register Your Company and Admin Account
        </p>

        <form onSubmit={handleSubmit} className="kpi-360-register-form" aria-label="Company registration form">
          <div className="kpi-360-register-group">
            <label htmlFor="companyName" className="kpi-360-register-label">
              Company Name
            </label>
            <input
              type="text"
              id="companyName"
              name="companyName"
              placeholder="Enter company name"
              value={formData.companyName}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.companyName}
              aria-describedby={errors.companyName ? "companyName-error" : undefined}
              required
            />
            {errors.companyName && (
              <span id="companyName-error" className="kpi-360-register-error">
                {errors.companyName}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="companyDomain" className="kpi-360-register-label">
              Company Domain
            </label>
            <input
              type="text"
              id="companyDomain"
              name="companyDomain"
              placeholder="e.g., example.com"
              value={formData.companyDomain}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.companyDomain}
              aria-describedby={errors.companyDomain ? "companyDomain-error" : undefined}
              required
            />
            {errors.companyDomain && (
              <span id="companyDomain-error" className="kpi-360-register-error">
                {errors.companyDomain}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="companyindustry" className="kpi-360-register-label">
              Industry
            </label>
            <input
              type="text"
              id="companyindustry"
              name="companyindustry"
              placeholder="e.g., Technology, Finance"
              value={formData.companyindustry}
              onChange={handleChange}
              className="kpi-360-register-input"
            />
          </div>

          {/* <div className="kpi-360-register-group">
            <label htmlFor="companyLogo" className="kpi-360-register-label">
              Company Logo (Optional)
            </label>
            <input
              type="file"
              id="companyLogo"
              accept="image/*"
              onChange={handleLogoUpload}
              className="kpi-360-register-input"
              aria-describedby={errors.companyLogo ? "companyLogo-error" : undefined}
            />
            {formData.companyLogoPreview && (
              <img
                src={formData.companyLogoPreview}
                alt="Company logo preview"
                className="kpi-360-register-logo-preview"
              />
            )}
            {errors.companyLogo && (
              <span id="companyLogo-error" className="kpi-360-register-error">
                {errors.companyLogo}
              </span>
            )}
          </div> */}

          <div className="kpi-360-register-group">
            <label htmlFor="companycountry" className="kpi-360-register-label">
              Country
            </label>
            <select
              id="companycountry"
              name="companycountry"
              value={formData.companycountry}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.companycountry}
              aria-describedby={errors.companycountry ? "companycountry-error" : undefined}
              disabled={isCountryLoading}
              required
            >
              {isCountryLoading ? (
                <option>Loading countries...</option>
              ) : (
                countries.map(country => (
                  <option key={country.code} value={country.name}>
                    {country.name}
                  </option>
                ))
              )}
            </select>
            {errors.companycountry && (
              <span id="companycountry-error" className="kpi-360-register-error">
                {errors.companycountry}
              </span>
            )}
            {countryError && (
              <span className="kpi-360-register-error">{countryError}</span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="companytimezone" className="kpi-360-register-label">
              Timezone
            </label>
            <select
              id="companytimezone"
              name="companytimezone"
              value={formData.companytimezone}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.companytimezone}
              aria-describedby={errors.companytimezone ? "companytimezone-error" : undefined}
              disabled={isCountryLoading || !timezones.length}
              required
            >
              {timezones.length ? (
                timezones.map(tz => (
                  <option key={tz.name} value={tz.name}>
                    {tz.name} (UTC{tz.utcOffsetStr})
                  </option>
                ))
              ) : (
                <option>Loading timezones...</option>
              )}
            </select>
            {errors.companytimezone && (
              <span id="companytimezone-error" className="kpi-360-register-error">
                {errors.companytimezone}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="companysubscriptionPlan" className="kpi-360-register-label">
              Subscription Plan
            </label>
            <select
              id="companysubscriptionPlan"
              name="companysubscriptionPlan"
              value={formData.companysubscriptionPlan}
              onChange={handleChange}
              className="kpi-360-register-input"
            >
              <option value="FREE">Free</option>
              <option value="PRO">Pro</option>
              <option value="ENTERPRISE">Enterprise</option>
            </select>
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="empName" className="kpi-360-register-label">
              Admin Name
            </label>
            <input
              type="text"
              id="empName"
              name="empName"
              placeholder="Enter admin name"
              value={formData.empName}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.empName}
              aria-describedby={errors.empName ? "empName-error" : undefined}
              required
            />
            {errors.empName && (
              <span id="empName-error" className="kpi-360-register-error">
                {errors.empName}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="empemail" className="kpi-360-register-label">
              Admin Email
            </label>
            <input
              type="email"
              id="empemail"
              name="empemail"
              placeholder="Enter admin email"
              value={formData.empemail}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.empemail}
              aria-describedby={errors.empemail ? "empemail-error" : undefined}
              required
            />
            {errors.empemail && (
              <span id="empemail-error" className="kpi-360-register-error">
                {errors.empemail}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="emppasswordHash" className="kpi-360-register-label">
              Password
            </label>
            <input
              type="password"
              id="emppasswordHash"
              name="emppasswordHash"
              placeholder="Enter password"
              value={formData.emppasswordHash}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.emppasswordHash}
              aria-describedby={errors.emppasswordHash ? "emppasswordHash-error" : undefined}
              required
            />
            {errors.emppasswordHash && (
              <span id="emppasswordHash-error" className="kpi-360-register-error">
                {errors.emppasswordHash}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="confirmPassword" className="kpi-360-register-label">
              Confirm Password
            </label>
            <input
              type="password"
              id="confirmPassword"
              name="confirmPassword"
              placeholder="Confirm password"
              value={formData.confirmPassword}
              onChange={handleChange}
              className="kpi-360-register-input"
              aria-invalid={!!errors.confirmPassword}
              aria-describedby={errors.confirmPassword ? "confirmPassword-error" : undefined}
              required
            />
            {errors.confirmPassword && (
              <span id="confirmPassword-error" className="kpi-360-register-error">
                {errors.confirmPassword}
              </span>
            )}
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="empphone" className="kpi-360-register-label">
              Phone (Optional)
            </label>
            <input
              type="text"
              id="empphone"
              name="empphone"
              placeholder="Enter phone number"
              value={formData.empphone}
              onChange={handleChange}
              className="kpi-360-register-input"
            />
          </div>

          <div className="kpi-360-register-group">
            <label htmlFor="empType" className="kpi-360-register-label">
              Employee Type
            </label>
            <select
              id="empType"
              name="empType"
              value={formData.empType}
              onChange={handleChange}
              className="kpi-360-register-input"
            >
              <option value="FULL_TIME">Full Time</option>
              <option value="PART_TIME">Part Time</option>
              <option value="CONTRACTOR">Contractor</option>
            </select>
          </div>

          <button
            type="submit"
            className="kpi-360-register-btn"
            disabled={isLoading || isCountryLoading}
            aria-busy={isLoading}
          >
            {isLoading ? "Signing up..." : "CREATE COMPANY ACCOUNT"}
          </button>
        </form>

        <p className="kpi-360-register-login">
          Already have an account?{" "}
          <Link to="/" className="kpi-360-register-forgot">
            Login here
          </Link>
        </p>
      </div>
    </div>
  );
};

export default Register;