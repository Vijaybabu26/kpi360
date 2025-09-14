import axios from "axios";
import { useEffect, useState } from "react";
import { baseUrl, CompanyProfileurl } from "../../Components/StringConstants/CommonScript";
import "./CompanyProfile.css";

const CompanyProfile = () => {
  const [company, setCompany] = useState(null);
  const [formData, setFormData] = useState({});
  const [logoFile, setLogoFile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [logoPreview, setLogoPreview] = useState(null);

  const fetchCompany = async () => {
    setLoading(true);
    setError(null);
    const companyId = sessionStorage.getItem("companyId");
    const token = sessionStorage.getItem("accessToken");

    if (!companyId || !token) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(`${baseUrl}${CompanyProfileurl}${companyId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      const fetchedData = response.data;
      setCompany(fetchedData);
      setFormData({
        companyName: fetchedData.companyName,
        companyDomain: fetchedData.companyDomain,
        companyindustry: fetchedData.companyIndustry,
        companyisActive: fetchedData.companyIsActive,
        companytimezone: fetchedData.companyTimezone,
        companycountry: fetchedData.companyCountry,
        companysubscriptionPlan: fetchedData.companySubscriptionPlan,
      });

      // Corrected logo preview logic
      if (fetchedData.companyLogo) {
        setLogoPreview(baseUrl + fetchedData.companyLogo.replace(/\\/g, '/'));
      } else {
        setLogoPreview(null);
      }
    } catch (err) {
      setError("Failed to load company data.");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCompany();
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleLogoChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        setLogoPreview(reader.result);
      };
      reader.readAsDataURL(file);
      setLogoFile(file);
    } else {
      setLogoFile(null);
      setLogoPreview(null);
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    const companyId = sessionStorage.getItem("companyId");
    const changedByEmpId = sessionStorage.getItem("empId");
    const token = sessionStorage.getItem("accessToken");

    if (!companyId || !token || !changedByEmpId) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    const data = new FormData();
    data.append(
      "companyData",
      new Blob([JSON.stringify(formData)], { type: "application/json" })
    );

    if (logoFile) {
      data.append("companyLogo", logoFile);
    }

    const url = `${baseUrl}${CompanyProfileurl}${companyId}?changedByEmpId=${changedByEmpId}`;

    try {
      await axios.put(url, data, {
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "multipart/form-data",
        },
      });
      setIsEditing(false);
      fetchCompany();
    } catch (err) {
      setError("Failed to save company data.");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleEditClick = () => {
    setIsEditing(true);
  };

  const handleCancelClick = () => {
    setIsEditing(false);
    // Reset form data and logo preview to the original company data
    setFormData({
      companyName: company.companyName,
      companyDomain: company.companyDomain,
      companyindustry: company.companyIndustry,
      companyisActive: company.companyIsActive,
      companytimezone: company.companyTimezone,
      companycountry: company.companyCountry,
      companysubscriptionPlan: company.companySubscriptionPlan,
    });
    setLogoFile(null);
    if (company.companyLogo) {
      setLogoPreview(baseUrl + company.companyLogo.replace(/\\/g, '/'));
    } else {
      setLogoPreview(null);
    }
  };

  if (loading) {
    return <p className="kpi-360-company-profile-loading">Loading...</p>;
  }

  if (error) {
    return <p className="kpi-360-company-profile-error">{error}</p>;
  }

  return (
    <div className="kpi-360-company-profile-container">
      <div className="kpi-360-company-profile-header">
        <div className="kpi-360-company-profile-logo">
          {logoPreview ? (
            <img
              src={logoPreview}
              alt={`${company.companyName} logo`}
              className="kpi-360-company-profile-logo-img"
            />
          ) : (
            <div className="kpi-360-company-profile-logo-placeholder">
              {company.companyName ? company.companyName.charAt(0) : "C"}
            </div>
          )}
        </div>
        <div className="kpi-360-company-profile-header-info">
          <h1 className="kpi-360-company-profile-title">
            {isEditing ? "Edit Company Profile" : "View Company Details"}
          </h1>
          <p className="kpi-360-company-profile-subtitle">
            {isEditing ? "Update your company's information." : "View and manage your company's information."}
          </p>
        </div>
        {!isEditing && (
          <button className="kpi-360-company-profile-view-btn" onClick={handleEditClick}>
            Edit Company Profile
          </button>
        )}
      </div>
      <hr/>
      <div className="kpi-360-company-profile-form">
        <h2 className="kpi-360-company-profile-section-title">
          Company Details
        </h2>

        {isEditing ? (
          <form onSubmit={handleSave}>
            <div className="kpi-360-company-profile-field">
              <label>Company Name</label>
              <input
                type="text"
                name="companyName"
                value={formData.companyName || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Company Domain</label>
              <input
                type="text"
                name="companyDomain"
                value={formData.companyDomain || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Industry</label>
              <input
                type="text"
                name="companyindustry"
                value={formData.companyindustry || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Status</label>
              <div className="kpi-360-company-profile-checkbox">
                <input
                  type="checkbox"
                  name="companyisActive"
                  checked={formData.companyisActive || false}
                  onChange={handleChange}
                />
                <span>Active</span>
              </div>
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Company Logo</label>
              <div className="kpi-360-company-profile-logo-upload">
                <img
                  src={logoPreview || "https://placehold.co/64x64/E5E7EB/6B7280?text=Logo"}
                  alt="Company logo"
                  className="kpi-360-company-profile-logo-preview"
                />
                <input
                  type="file"
                  onChange={handleLogoChange}
                  className="kpi-360-company-profile-file-input"
                />
              </div>
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Timezone</label>
              <input
                type="text"
                name="companytimezone"
                value={formData.companytimezone || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Country</label>
              <input
                type="text"
                name="companycountry"
                value={formData.companycountry || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-field">
              <label>Subscription Plan</label>
              <input
                type="text"
                name="companysubscriptionPlan"
                value={formData.companysubscriptionPlan || ""}
                onChange={handleChange}
                className="kpi-360-company-profile-input"
              />
            </div>
            <div className="kpi-360-company-profile-actions">
              <button
                type="button"
                className="kpi-360-company-profile-cancel-btn"
                onClick={handleCancelClick}
              >
                Cancel
              </button>
              <button type="submit" className="kpi-360-company-profile-save-btn">
                Save Changes
              </button>
            </div>
          </form>
        ) : (
          <div className="kpi-360-company-profile-details">
            <p><strong>Company Name:</strong> {company.companyName}</p>
            <p><strong>Domain:</strong> {company.companyDomain}</p>
            <p><strong>Industry:</strong> {company.companyIndustry}</p>
            <p><strong>Status:</strong> {company.companyisActive ? "Active" : "Inactive"}</p>
            <p><strong>Timezone:</strong> {company.companyTimezone}</p>
            <p><strong>Country:</strong> {company.companyCountry}</p>
            <p><strong>Subscription Plan:</strong> {company.companySubscriptionPlan}</p>
            <p><strong>Created On:</strong> {new Date(company.companyCreatedOn).toLocaleString()}</p>
            <p><strong>Updated On:</strong> {new Date(company.companyUpdatedOn).toLocaleString()}</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default CompanyProfile;