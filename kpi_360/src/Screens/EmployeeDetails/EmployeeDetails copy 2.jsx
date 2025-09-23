import axios from "axios";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./EmployeeDetails.css";
import LeaveManagement from "./LeaveManagement";

const EmployeeDetails = () => {
  const { empId } = useParams();
  const navigate = useNavigate();
  const [employee, setEmployee] = useState(null);
  const [departments, setDepartments] = useState([]);
  const [trainings, setTrainings] = useState([]);
  const [kpis, setKpis] = useState([]);
  const [roles, setRoles] = useState([]);
  const [skills, setSkills] = useState([]);
  const [loading, setLoading] = useState({
    profile: true,
    trainings: false,
    kpis: false,
    roles: false,
    skills: false,
  });
  const [error, setError] = useState(null);
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("edit");
  const [formData, setFormData] = useState({
    empName: "",
    empdesignation: "",
    empemail: "",
    empphone: "",
    empdepartmentId: "",
    empType: "FULL_TIME",
    empprofilePhotoFile: null,
    empisActive: true,
  });
  const [roleFormData, setRoleFormData] = useState({ roleId: "" });
  const [skillFormData, setSkillFormData] = useState({ skillName: "", proficiency: "BEGINNER" });
  const [availableRoles, setAvailableRoles] = useState([]);
  const [availableSkills, setAvailableSkills] = useState([]);
  const [editEmpId, setEditEmpId] = useState(null);
  const [currentPhoto, setCurrentPhoto] = useState(null);
  const [photoPreview, setPhotoPreview] = useState(null);
  const [activeTab, setActiveTab] = useState("trainings");
  const [kpiFilters, setKpiFilters] = useState({ startDate: "", endDate: "" });

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");
  const userRoles = JSON.parse(sessionStorage.getItem("roles") || "[]");
  const isAdmin = userRoles.includes("ADMIN");

  // Fetch employee details
  const fetchEmployee = async () => {
    if (!empId || !token) {
      setError("Invalid employee ID or session expired.");
      setLoading((prev) => ({ ...prev, profile: false }));
      return;
    }

    setLoading((prev) => ({ ...prev, profile: true }));
    setError(null);

    try {
      const response = await axios.get(`${baseUrl}employee/${empId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setEmployee(response.data);
        setFormData({
          empName: response.data.empName,
          empdesignation: response.data.empdesignation,
          empemail: response.data.empemail,
          empphone: response.data.empphone,
          empdepartmentId: response.data.empdepartmentId || "",
          empType: response.data.empType,
          empisActive: response.data.empisActive,
          empprofilePhotoFile: null,
        });
        setCurrentPhoto(response.data.empprofilePhoto ? `${baseUrl}${response.data.empprofilePhoto}` : null);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load employee details.");
    } finally {
      setLoading((prev) => ({ ...prev, profile: false }));
    }
  };

  // Fetch departments
  const fetchDepartments = async () => {
    if (!companyId || !token) return;
    try {
      const response = await axios.get(`${baseUrl}department?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setDepartments(response.data.departments || []);
    } catch (err) {
      console.error("Failed to load departments:", err);
    }
  };

  // Fetch trainings
  const fetchTrainings = async () => {
    setLoading((prev) => ({ ...prev, trainings: true }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/trainings`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setTrainings(response.data.trainings || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load trainings.");
    } finally {
      setLoading((prev) => ({ ...prev, trainings: false }));
    }
  };

  // Fetch KPIs
  const fetchKpis = async () => {
    setLoading((prev) => ({ ...prev, kpis: true }));
    try {
      const params = {};
      if (kpiFilters.startDate) params.startDate = kpiFilters.startDate;
      if (kpiFilters.endDate) params.endDate = kpiFilters.endDate;
      const response = await axios.get(`${baseUrl}employee/${empId}/kpis`, {
        headers: { Authorization: `Bearer ${token}` },
        params,
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setKpis(response.data.kpis || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load KPIs.");
    } finally {
      setLoading((prev) => ({ ...prev, kpis: false }));
    }
  };

  // Fetch roles
  const fetchRoles = async () => {
    setLoading((prev) => ({ ...prev, roles: true }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/roles`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setRoles(response.data.roles || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load roles.");
    } finally {
      setLoading((prev) => ({ ...prev, roles: false }));
    }
  };

  // Fetch available roles
  const fetchAvailableRoles = async () => {
    if (!companyId || !token) return;
    try {
      const response = await axios.get(`${baseUrl}roles?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setAvailableRoles(response.data.roles || []);
    } catch (err) {
      console.error("Failed to load available roles:", err);
    }
  };

  // Fetch skills
  const fetchSkills = async () => {
    setLoading((prev) => ({ ...prev, skills: true }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/skills`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setSkills(response.data.skills || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load skills.");
    } finally {
      setLoading((prev) => ({ ...prev, skills: false }));
    }
  };

  // Fetch available skills
  const fetchAvailableSkills = async () => {
    if (!companyId || !token) return;
    try {
      const response = await axios.get(`${baseUrl}company/${companyId}/skills`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setAvailableSkills(response.data.skills || []);
    } catch (err) {
      console.error("Failed to load available skills:", err);
    }
  };

  // Handle form changes
  const handleChange = (e) => {
    const { name, value, files } = e.target;
    if (name === "empprofilePhotoFile") {
      const file = files && files[0];
      setFormData((prev) => ({ ...prev, empprofilePhotoFile: file }));
      if (file) {
        const reader = new FileReader();
        reader.onloadend = () => setPhotoPreview(reader.result);
        reader.readAsDataURL(file);
      } else {
        setPhotoPreview(null);
      }
    } else {
      setFormData((prev) => ({ ...prev, [name]: value }));
    }
  };

  // Handle role form changes
  const handleRoleChange = (e) => {
    const { name, value } = e.target;
    setRoleFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Handle skill form changes
  const handleSkillChange = (e) => {
    const { name, value } = e.target;
    setSkillFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Save updated employee
  const handleSave = async (e) => {
    e.preventDefault();

    if (!changedByEmpId) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    try {
      const payload = new FormData();
      const employeeData = {
        ...formData,
        empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
      };
      payload.append("employeeData", JSON.stringify(employeeData));
      if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

      const response = await axios.put(
        `${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`,
        payload,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      setAlert({ title: "Success", message: response.data.message || "Employee updated successfully." });
      setShowForm(false);
      setFormData({
        empName: "",
        empdesignation: "",
        empemail: "",
        empphone: "",
        empdepartmentId: "",
        empType: "FULL_TIME",
        empprofilePhotoFile: null,
        empisActive: true,
      });
      setPhotoPreview(null);
      setCurrentPhoto(null);
      fetchEmployee();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to update employee." });
    }
  };

  // Assign role
  const handleAssignRole = async (e) => {
    e.preventDefault();

    if (!changedByEmpId) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    try {
      const response = await axios.post(
        `${baseUrl}employee/${empId}/roles?changedByEmpId=${changedByEmpId}`,
        { roleId: Number(roleFormData.roleId) },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      setAlert({ title: "Success", message: response.data.message || "Role assigned successfully." });
      setRoleFormData({ roleId: "" });
      fetchRoles();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to assign role." });
    }
  };

  // Remove role
  const handleRemoveRole = (roleId) => {
    setConfirmBox({
      title: "Confirm Remove Role",
      message: "Are you sure you want to remove this role?",
      onConfirm: async () => {
        try {
          const response = await axios.delete(
            `${baseUrl}employee/${empId}/roles/${roleId}?changedByEmpId=${changedByEmpId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "Role removed successfully." });
          fetchRoles();
        } catch (err) {
          setAlert({ title: "Error", message: err.response?.data?.message || "Failed to remove role." });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Add/Edit skill
  const handleSaveSkill = async (e) => {
    e.preventDefault();

    if (!changedByEmpId) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    try {
      const response = await axios.post(
        `${baseUrl}employee/${empId}/skills?changedByEmpId=${changedByEmpId}`,
        skillFormData,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      setAlert({ title: "Success", message: response.data.message || "Skill saved successfully." });
      setSkillFormData({ skillName: "", proficiency: "BEGINNER" });
      fetchSkills();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save skill." });
    }
  };

  // Remove skill
  const handleRemoveSkill = (skillId) => {
    setConfirmBox({
      title: "Confirm Remove Skill",
      message: "Are you sure you want to remove this skill?",
      onConfirm: async () => {
        try {
          const response = await axios.delete(
            `${baseUrl}employee/${empId}/skills/${skillId}?changedByEmpId=${changedByEmpId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "Skill removed successfully." });
          fetchSkills();
        } catch (err) {
          setAlert({ title: "Error", message: err.response?.data?.message || "Failed to remove skill." });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Handle edit
  const handleEdit = (employee, setFormMode, setEditEmpId, setFormData, setCurrentPhoto, setPhotoPreview, setShowForm) => {
    setFormMode("edit");
    setEditEmpId(employee.empId);
    setFormData({
      empName: employee.empName,
      empdesignation: employee.empdesignation,
      empemail: employee.empemail,
      empphone: employee.empphone,
      empdepartmentId: employee.empdepartmentId || "",
      empType: employee.empType,
      empprofilePhotoFile: null,
      empisActive: employee.empisActive,
    });
    setCurrentPhoto(employee.empprofilePhoto ? `${baseUrl}${employee.empprofilePhoto}` : null);
    setPhotoPreview(null);
    setShowForm(true);
  };

  // Handle delete
  const handleDelete = (empId, changedByEmpId, token, setConfirmBox, setAlert, callback) => {
    setConfirmBox({
      title: "Confirm Delete",
      message: "Are you sure you want to delete this employee?",
      onConfirm: async () => {
        try {
          const response = await axios.delete(`${baseUrl}employee/${empId}?changedByEmpId=${changedByEmpId}`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          setAlert({ title: "Success", message: response.data.message || "Employee deleted successfully." });
          callback();
        } catch (err) {
          setAlert({ title: "Error", message: err.response?.data?.message || "Failed to delete employee." });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Handle tab change
  const handleTabChange = (tab) => {
    setActiveTab(tab);
    if (tab === "trainings" && trainings.length === 0) fetchTrainings();
    if (tab === "kpis" && kpis.length === 0) fetchKpis();
    if (tab === "roles" && roles.length === 0) fetchRoles();
    if (tab === "skills" && skills.length === 0) fetchSkills();
  };

  useEffect(() => {
    fetchEmployee();
    fetchDepartments();
    fetchAvailableRoles();
    fetchAvailableSkills();
  }, [empId]);

  useEffect(() => {
    if (activeTab === "kpis") fetchKpis();
  }, [kpiFilters]);

  if (loading.profile) return <p className="kpi-360-employeedetails-loading">Loading...</p>;
  if (error) return <p className="kpi-360-employeedetails-error">{error}</p>;
  if (!employee) return <p className="kpi-360-employeedetails-error">Employee not found.</p>;

  return (
    <div className="kpi-360-employeedetails-container">
      <div className="kpi-360-employeedetails-header">
        <h1 className="kpi-360-employeedetails-title">Employee Details</h1>
        <button
          className="kpi-360-employeedetails-back-btn"
          onClick={() => navigate("/employee")}
        >
          Back to Directory
        </button>
      </div>

      {/* Profile Section */}
      <div className="kpi-360-employeedetails-profile-card">
        <div className="kpi-360-employeedetails-profile">
          <div className="kpi-360-employeedetails-photo-section">
            {employee.empprofilePhoto ? (
              <img
                src={`${baseUrl}${employee.empprofilePhoto}`}
                alt={employee.empName}
                className="kpi-360-employeedetails-photo"
              />
            ) : (
              <div className="kpi-360-employeedetails-photo-placeholder">
                {employee.empName?.charAt(0) || "👤"}
              </div>
            )}
          </div>
          <div className="kpi-360-employeedetails-info">
            <div className="kpi-360-employeedetails-field">
              <label>Full Name:</label>
              <span>{employee.empName}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Designation:</label>
              <span>{employee.empdesignation || "N/A"}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Email:</label>
              <span>{employee.empemail}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Phone:</label>
              <span>{employee.empphone || "N/A"}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Department:</label>
              <span>
                {departments.find((d) => d.deptId === employee.empdepartmentId)?.deptName || "N/A"}
              </span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Company:</label>
              <span>{employee.empcompanyName || "N/A"}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Joined On:</label>
              <span>{new Date(employee.empdateJoined).toLocaleDateString()}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Status:</label>
              <span className={`kpi-360-employeedetails-status ${employee.empisActive ? "active" : "inactive"}`}>
                {employee.empisActive ? "Active" : "Inactive"}
              </span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Type:</label>
              <span>{employee.empType}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Last Login:</label>
              <span>{employee.emplastLogin ? new Date(employee.emplastLogin).toLocaleString() : "N/A"}</span>
            </div>
            <div className="kpi-360-employeedetails-field">
              <label>Online:</label>
              <span>{employee.empisOnline ? "Yes" : "No"}</span>
            </div>
            {isAdmin && (
              <div className="kpi-360-employeedetails-actions">
                <button
                  title="Edit"
                  onClick={() =>
                    handleEdit(
                      employee,
                      setFormMode,
                      setEditEmpId,
                      setFormData,
                      setCurrentPhoto,
                      setPhotoPreview,
                      setShowForm
                    )
                  }
                  className="kpi-360-employeedetails-edit-btn"
                >
                  ✏️ Edit
                </button>
                <button
                  title="Delete"
                  onClick={() =>
                    handleDelete(empId, changedByEmpId, token, setConfirmBox, setAlert, () => navigate("/employee"))
                  }
                  className="kpi-360-employeedetails-delete-btn"
                >
                  🗑️ Delete
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Tabs Section */}
      <div className="kpi-360-employeedetails-tabs">
        {[
          "trainings",
          "kpis",
          ...(isAdmin ? ["leaveManagement"] : []),
          "roles",
          "skills",
        ].map((tab) => (
          <button
            key={tab}
            className={`kpi-360-employeedetails-tab ${activeTab === tab ? "active" : ""}`}
            onClick={() => handleTabChange(tab)}
          >
            {tab.charAt(0).toUpperCase() + tab.slice(1).replace(/([A-Z])/g, " $1")}
          </button>
        ))}
      </div>

      <div className="kpi-360-employeedetails-content">
        {activeTab === "leaveManagement" && isAdmin && (
          <LeaveManagement
            empId={empId}
            companyId={companyId}
            token={token}
            changedByEmpId={changedByEmpId}
            isAdmin={isAdmin}
            setAlert={setAlert}
            setConfirmBox={setConfirmBox}
          />
        )}
        {activeTab === "trainings" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Trainings</h2>
            {loading.trainings ? (
              <p>Loading trainings...</p>
            ) : trainings.length === 0 ? (
              <p>No trainings found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Course Name</th>
                    <th>Provider</th>
                    <th>Completion Date</th>
                    <th>Score</th>
                    <th>Feedback</th>
                  </tr>
                </thead>
                <tbody>
                  {trainings.map((t) => (
                    <tr key={t.trainingId}>
                      <td>{t.courseName}</td>
                      <td>{t.provider || "N/A"}</td>
                      <td>{t.completionDate ? new Date(t.completionDate).toLocaleDateString() : "N/A"}</td>
                      <td>{t.score || "N/A"}</td>
                      <td>{t.feedback || "N/A"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "kpis" && (
          <div className="kpi-360-employeedetails-section">
            <h2>KPIs</h2>
            <div className="kpi-360-employeedetails-filters">
              <input
                type="date"
                value={kpiFilters.startDate}
                onChange={(e) => setKpiFilters((prev) => ({ ...prev, startDate: e.target.value }))}
                placeholder="Start Date"
              />
              <input
                type="date"
                value={kpiFilters.endDate}
                onChange={(e) => setKpiFilters((prev) => ({ ...prev, endDate: e.target.value }))}
                placeholder="End Date"
              />
            </div>
            {loading.kpis ? (
              <p>Loading KPIs...</p>
            ) : kpis.length === 0 ? (
              <p>No KPIs found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>KPI Name</th>
                    <th>Category</th>
                    <th>Target</th>
                    <th>Achieved</th>
                    <th>Progress (%)</th>
                    <th>Period</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {kpis.map((k) => (
                    <tr key={k.empKpiId}>
                      <td>{k.kpiName}</td>
                      <td>{k.kpiCategory || "N/A"}</td>
                      <td>{k.targetValue}</td>
                      <td>{k.achievedValue || "N/A"}</td>
                      <td>{k.progressPercentage || "N/A"}</td>
                      <td>
                        {k.periodStart && k.periodEnd
                          ? `${new Date(k.periodStart).toLocaleDateString()} - ${new Date(k.periodEnd).toLocaleDateString()}`
                          : "N/A"}
                      </td>
                      <td>{k.status}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        

        {activeTab === "roles" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Roles</h2>
            {isAdmin && (
              <form onSubmit={handleAssignRole} className="kpi-360-employeedetails-role-form">
                <div className="kpi-360-employeedetails-field">
                  <label>Assign Role</label>
                  <select
                    name="roleId"
                    value={roleFormData.roleId}
                    onChange={handleRoleChange}
                    required
                  >
                    <option value="">Select Role</option>
                    {availableRoles.map((role) => (
                      <option key={role.roleId} value={role.roleId}>{role.roleName}</option>
                    ))}
                  </select>
                </div>
                <button type="submit" className="kpi-360-employeedetails-save-btn">
                  Assign Role
                </button>
              </form>
            )}
            {loading.roles ? (
              <p>Loading roles...</p>
            ) : roles.length === 0 ? (
              <p>No roles assigned.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Role Name</th>
                    <th>Description</th>
                    {isAdmin && <th>Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {roles.map((role) => (
                    <tr key={role.roleId}>
                      <td>{role.roleName}</td>
                      <td>{role.description || "N/A"}</td>
                      {isAdmin && (
                        <td>
                          <button
                            title="Remove Role"
                            onClick={() => handleRemoveRole(role.roleId)}
                            className="kpi-360-employeedetails-delete-btn"
                          >
                            🗑️
                          </button>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "skills" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Skills</h2>
            {isAdmin && (
              <form onSubmit={handleSaveSkill} className="kpi-360-employeedetails-skill-form">
                <div className="kpi-360-employeedetails-field">
                  <label>Skill Name</label>
                  <input
                    type="text"
                    name="skillName"
                    value={skillFormData.skillName}
                    onChange={handleSkillChange}
                    required
                  />
                </div>
                <div className="kpi-360-employeedetails-field">
                  <label>Proficiency</label>
                  <select
                    name="proficiency"
                    value={skillFormData.proficiency}
                    onChange={handleSkillChange}
                    required
                  >
                    <option value="BEGINNER">Beginner</option>
                    <option value="INTERMEDIATE">Intermediate</option>
                    <option value="ADVANCED">Advanced</option>
                  </select>
                </div>
                <button type="submit" className="kpi-360-employeedetails-save-btn">
                  Add Skill
                </button>
              </form>
            )}
            {loading.skills ? (
              <p>Loading skills...</p>
            ) : skills.length === 0 ? (
              <p>No skills assigned.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Skill Name</th>
                    <th>Proficiency</th>
                    {isAdmin && <th>Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {skills.map((skill) => (
                    <tr key={skill.skillId}>
                      <td>{skill.skillName}</td>
                      <td>{skill.proficiency}</td>
                      {isAdmin && (
                        <td>
                          <button
                            title="Remove Skill"
                            onClick={() => handleRemoveSkill(skill.skillId)}
                            className="kpi-360-employeedetails-delete-btn"
                          >
                            🗑️
                          </button>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}
      </div>

      {showForm && (
        <div className="kpi-360-employeedetails-form-overlay">
          <div className="kpi-360-employeedetails-form-box">
            <h2>Edit Employee</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-employeedetails-field">
                <label>Full Name</label>
                <input
                  type="text"
                  name="empName"
                  value={formData.empName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Designation</label>
                <input
                  type="text"
                  name="empdesignation"
                  value={formData.empdesignation}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Email</label>
                <input
                  type="email"
                  name="empemail"
                  value={formData.empemail}
                  onChange={handleChange}
                  required
                  disabled
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Phone</label>
                <input
                  type="tel"
                  name="empphone"
                  value={formData.empphone}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Department</label>
                <select
                  name="empdepartmentId"
                  value={formData.empdepartmentId}
                  onChange={handleChange}
                >
                  <option value="">None</option>
                  {departments.map((dept) => (
                    <option key={dept.deptId} value={dept.deptId}>
                      {dept.deptName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Employee Type</label>
                <select
                  name="empType"
                  value={formData.empType}
                  onChange={handleChange}
                  required
                >
                  <option value="FULL_TIME">Full Time</option>
                  <option value="PART_TIME">Part Time</option>
                  <option value="CONTRACTOR">Contractor</option>
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Status</label>
                <select
                  name="empisActive"
                  value={formData.empisActive}
                  onChange={handleChange}
                >
                  <option value={true}>Active</option>
                  <option value={false}>Inactive</option>
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Profile Photo</label>
                <input
                  type="file"
                  name="empprofilePhotoFile"
                  onChange={handleChange}
                  accept="image/*"
                  className="kpi-360-employeedetails-file-input"
                />
                {photoPreview && (
                  <div className="kpi-360-employeedetails-photo-preview">
                    <p>Preview</p>
                    <img
                      src={photoPreview}
                      alt="Preview"
                      className="kpi-360-employeedetails-preview-img"
                    />
                  </div>
                )}
                {currentPhoto && !photoPreview && (
                  <div className="kpi-360-employeedetails-photo-preview">
                    <p>Current Photo</p>
                    <img
                      src={currentPhoto}
                      alt="Current Profile"
                      className="kpi-360-employeedetails-preview-img"
                    />
                  </div>
                )}
              </div>
              <div className="kpi-360-employeedetails-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowForm(false);
                    setFormData({
                      empName: "",
                      empdesignation: "",
                      empemail: "",
                      empphone: "",
                      empdepartmentId: "",
                      empType: "FULL_TIME",
                      empprofilePhotoFile: null,
                      empisActive: true,
                    });
                    setPhotoPreview(null);
                    setCurrentPhoto(null);
                  }}
                  className="kpi-360-employeedetails-cancel-btn"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-employeedetails-save-btn"
                >
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {alert && <AlertBox title={alert.title} message={alert.message} onClose={() => setAlert(null)} />}
      {confirmBox && <ConfirmationBox {...confirmBox} />}
    </div>
  );
};

export default EmployeeDetails;
// import axios from "axios";
// import { useEffect, useState } from "react";
// import { useNavigate, useParams } from "react-router-dom";
// import AlertBox from "../../Components/Alertbox/Alertbox";
// import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
// import { baseUrl } from "../../Components/StringConstants/CommonScript";
// import "./EmployeeDetails.css";

// const EmployeeDetails = () => {
//   const { empId } = useParams();
//   const navigate = useNavigate();
//   const [employee, setEmployee] = useState(null);
//   const [departments, setDepartments] = useState([]);
//   const [trainings, setTrainings] = useState([]);
//   const [kpis, setKpis] = useState([]);
//   const [leaveBalances, setLeaveBalances] = useState([]);
//   const [leaveRequests, setLeaveRequests] = useState([]);
//   const [roles, setRoles] = useState([]);
//   const [skills, setSkills] = useState([]);
//   const [loading, setLoading] = useState({
//     profile: true,
//     trainings: false,
//     kpis: false,
//     leaveBalances: false,
//     leaveRequests: false,
//     roles: false,
//     skills: false,
//   });
//   const [error, setError] = useState(null);
//   const [alert, setAlert] = useState(null);
//   const [confirmBox, setConfirmBox] = useState(null);
//   const [showForm, setShowForm] = useState(false);
//   const [formMode, setFormMode] = useState("edit");
//   const [formData, setFormData] = useState({
//     empName: "",
//     empdesignation: "",
//     empemail: "",
//     empphone: "",
//     empdepartmentId: "",
//     empType: "FULL_TIME",
//     empprofilePhotoFile: null,
//     empisActive: true,
//   });
//   const [roleFormData, setRoleFormData] = useState({ roleId: "" });
//   const [skillFormData, setSkillFormData] = useState({ skillName: "", proficiency: "BEGINNER" });
//   const [availableRoles, setAvailableRoles] = useState([]);
//   const [availableSkills, setAvailableSkills] = useState([]);
//   const [editEmpId, setEditEmpId] = useState(null);
//   const [currentPhoto, setCurrentPhoto] = useState(null);
//   const [photoPreview, setPhotoPreview] = useState(null);
//   const [activeTab, setActiveTab] = useState("profile");
//   const [kpiFilters, setKpiFilters] = useState({ startDate: "", endDate: "" });
//   const [leaveBalanceYear, setLeaveBalanceYear] = useState(new Date().getFullYear());
//   const [leaveRequestFilters, setLeaveRequestFilters] = useState({ startDate: "", endDate: "" });

//   const companyId = sessionStorage.getItem("companyId");
//   const token = sessionStorage.getItem("accessToken");
//   const changedByEmpId = sessionStorage.getItem("empId");
//   const isAdmin = !!token;

//   // Fetch employee details
//   const fetchEmployee = async () => {
//     if (!empId || !token) {
//       setError("Invalid employee ID or session expired.");
//       setLoading((prev) => ({ ...prev, profile: false }));
//       return;
//     }

//     setLoading((prev) => ({ ...prev, profile: true }));
//     setError(null);

//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });

//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setEmployee(response.data);
//         setFormData({
//           empName: response.data.empName,
//           empdesignation: response.data.empdesignation,
//           empemail: response.data.empemail,
//           empphone: response.data.empphone,
//           empdepartmentId: response.data.empdepartmentId || "",
//           empType: response.data.empType,
//           empisActive: response.data.empisActive,
//           empprofilePhotoFile: null,
//         });
//         setCurrentPhoto(response.data.empprofilePhoto ? `${baseUrl}${response.data.empprofilePhoto}` : null);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load employee details.");
//     } finally {
//       setLoading((prev) => ({ ...prev, profile: false }));
//     }
//   };

//   // Fetch departments
//   const fetchDepartments = async () => {
//     if (!companyId || !token) return;
//     try {
//       const response = await axios.get(`${baseUrl}department?companyId=${companyId}`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       setDepartments(response.data.departments || []);
//     } catch (err) {
//       console.error("Failed to load departments:", err);
//     }
//   };

//   // Fetch trainings
//   const fetchTrainings = async () => {
//     setLoading((prev) => ({ ...prev, trainings: true }));
//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}/trainings`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setTrainings(response.data.trainings || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load trainings.");
//     } finally {
//       setLoading((prev) => ({ ...prev, trainings: false }));
//     }
//   };

//   // Fetch KPIs
//   const fetchKpis = async () => {
//     setLoading((prev) => ({ ...prev, kpis: true }));
//     try {
//       const params = {};
//       if (kpiFilters.startDate) params.startDate = kpiFilters.startDate;
//       if (kpiFilters.endDate) params.endDate = kpiFilters.endDate;
//       const response = await axios.get(`${baseUrl}employee/${empId}/kpis`, {
//         headers: { Authorization: `Bearer ${token}` },
//         params,
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setKpis(response.data.kpis || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load KPIs.");
//     } finally {
//       setLoading((prev) => ({ ...prev, kpis: false }));
//     }
//   };

//   // Fetch leave balances
//   const fetchLeaveBalances = async () => {
//     setLoading((prev) => ({ ...prev, leaveBalances: true }));
//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}/leave-balances`, {
//         headers: { Authorization: `Bearer ${token}` },
//         params: { year: leaveBalanceYear },
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setLeaveBalances(response.data.leaveBalances || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load leave balances.");
//     } finally {
//       setLoading((prev) => ({ ...prev, leaveBalances: false }));
//     }
//   };

//   // Fetch leave requests
//   const fetchLeaveRequests = async () => {
//     setLoading((prev) => ({ ...prev, leaveRequests: true }));
//     try {
//       const params = {};
//       if (leaveRequestFilters.startDate) params.startDate = leaveRequestFilters.startDate;
//       if (leaveRequestFilters.endDate) params.endDate = leaveRequestFilters.endDate;
//       const response = await axios.get(`${baseUrl}employee/${empId}/leave-requests`, {
//         headers: { Authorization: `Bearer ${token}` },
//         params,
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setLeaveRequests(response.data.leaveRequests || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load leave requests.");
//     } finally {
//       setLoading((prev) => ({ ...prev, leaveRequests: false }));
//     }
//   };

//   // Fetch roles
//   const fetchRoles = async () => {
//     setLoading((prev) => ({ ...prev, roles: true }));
//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}/roles`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setRoles(response.data.roles || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load roles.");
//     } finally {
//       setLoading((prev) => ({ ...prev, roles: false }));
//     }
//   };

//   // Fetch available roles
//   const fetchAvailableRoles = async () => {
//     if (!companyId || !token) return;
//     try {
//       const response = await axios.get(`${baseUrl}roles?companyId=${companyId}`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       setAvailableRoles(response.data.roles || []);
//     } catch (err) {
//       console.error("Failed to load available roles:", err);
//     }
//   };

//   // Fetch skills
//   const fetchSkills = async () => {
//     setLoading((prev) => ({ ...prev, skills: true }));
//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}/skills`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setSkills(response.data.skills || []);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load skills.");
//     } finally {
//       setLoading((prev) => ({ ...prev, skills: false }));
//     }
//   };

//   // Fetch available skills
//   const fetchAvailableSkills = async () => {
//     if (!companyId || !token) return;
//     try {
//       const response = await axios.get(`${baseUrl}company/${companyId}/skills`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       setAvailableSkills(response.data.skills || []);
//     } catch (err) {
//       console.error("Failed to load available skills:", err);
//     }
//   };

//   // Handle form changes
//   const handleChange = (e) => {
//     const { name, value, files } = e.target;
//     if (name === "empprofilePhotoFile") {
//       const file = files && files[0];
//       setFormData((prev) => ({ ...prev, empprofilePhotoFile: file }));
//       if (file) {
//         const reader = new FileReader();
//         reader.onloadend = () => setPhotoPreview(reader.result);
//         reader.readAsDataURL(file);
//       } else {
//         setPhotoPreview(null);
//       }
//     } else {
//       setFormData((prev) => ({ ...prev, [name]: value }));
//     }
//   };

//   // Handle role form changes
//   const handleRoleChange = (e) => {
//     const { name, value } = e.target;
//     setRoleFormData((prev) => ({ ...prev, [name]: value }));
//   };

//   // Handle skill form changes
//   const handleSkillChange = (e) => {
//     const { name, value } = e.target;
//     setSkillFormData((prev) => ({ ...prev, [name]: value }));
//   };

//   // Save updated employee
//   const handleSave = async (e) => {
//     e.preventDefault();

//     if (!changedByEmpId) {
//       setAlert({ title: "Error", message: "User session expired. Please log in again." });
//       return;
//     }

//     try {
//       const payload = new FormData();
//       const employeeData = {
//         ...formData,
//         empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
//       };
//       payload.append("employeeData", JSON.stringify(employeeData));
//       if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

//       const response = await axios.put(
//         `${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`,
//         payload,
//         {
//           headers: { Authorization: `Bearer ${token}` },
//         }
//       );

//       setAlert({ title: "Success", message: response.data.message || "Employee updated successfully." });
//       setShowForm(false);
//       setFormData({
//         empName: "",
//         empdesignation: "",
//         empemail: "",
//         empphone: "",
//         empdepartmentId: "",
//         empType: "FULL_TIME",
//         empprofilePhotoFile: null,
//         empisActive: true,
//       });
//       setPhotoPreview(null);
//       setCurrentPhoto(null);
//       fetchEmployee();
//     } catch (err) {
//       setAlert({ title: "Error", message: err.response?.data?.message || "Failed to update employee." });
//     }
//   };

//   // Assign role
//   const handleAssignRole = async (e) => {
//     e.preventDefault();

//     if (!changedByEmpId) {
//       setAlert({ title: "Error", message: "User session expired. Please log in again." });
//       return;
//     }

//     try {
//       const response = await axios.post(
//         `${baseUrl}employee/${empId}/roles?changedByEmpId=${changedByEmpId}`,
//         { roleId: Number(roleFormData.roleId) },
//         {
//           headers: { Authorization: `Bearer ${token}` },
//         }
//       );

//       setAlert({ title: "Success", message: response.data.message || "Role assigned successfully." });
//       setRoleFormData({ roleId: "" });
//       fetchRoles();
//     } catch (err) {
//       setAlert({ title: "Error", message: err.response?.data?.message || "Failed to assign role." });
//     }
//   };

//   // Remove role
//   const handleRemoveRole = (roleId) => {
//     setConfirmBox({
//       title: "Confirm Remove Role",
//       message: "Are you sure you want to remove this role?",
//       onConfirm: async () => {
//         try {
//           const response = await axios.delete(
//             `${baseUrl}employee/${empId}/roles/${roleId}?changedByEmpId=${changedByEmpId}`,
//             {
//               headers: { Authorization: `Bearer ${token}` },
//             }
//           );
//           setAlert({ title: "Success", message: response.data.message || "Role removed successfully." });
//           fetchRoles();
//         } catch (err) {
//           setAlert({ title: "Error", message: err.response?.data?.message || "Failed to remove role." });
//         } finally {
//           setConfirmBox(null);
//         }
//       },
//       onCancel: () => setConfirmBox(null),
//     });
//   };

//   // Add/Edit skill
//   const handleSaveSkill = async (e) => {
//     e.preventDefault();

//     if (!changedByEmpId) {
//       setAlert({ title: "Error", message: "User session expired. Please log in again." });
//       return;
//     }

//     try {
//       const response = await axios.post(
//         `${baseUrl}employee/${empId}/skills?changedByEmpId=${changedByEmpId}`,
//         skillFormData,
//         {
//           headers: { Authorization: `Bearer ${token}` },
//         }
//       );

//       setAlert({ title: "Success", message: response.data.message || "Skill saved successfully." });
//       setSkillFormData({ skillName: "", proficiency: "BEGINNER" });
//       fetchSkills();
//     } catch (err) {
//       setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save skill." });
//     }
//   };

//   // Remove skill
//   const handleRemoveSkill = (skillId) => {
//     setConfirmBox({
//       title: "Confirm Remove Skill",
//       message: "Are you sure you want to remove this skill?",
//       onConfirm: async () => {
//         try {
//           const response = await axios.delete(
//             `${baseUrl}employee/${empId}/skills/${skillId}?changedByEmpId=${changedByEmpId}`,
//             {
//               headers: { Authorization: `Bearer ${token}` },
//             }
//           );
//           setAlert({ title: "Success", message: response.data.message || "Skill removed successfully." });
//           fetchSkills();
//         } catch (err) {
//           setAlert({ title: "Error", message: err.response?.data?.message || "Failed to remove skill." });
//         } finally {
//           setConfirmBox(null);
//         }
//       },
//       onCancel: () => setConfirmBox(null),
//     });
//   };

//   // Handle tab change
//   const handleTabChange = (tab) => {
//     setActiveTab(tab);
//     if (tab === "trainings" && trainings.length === 0) fetchTrainings();
//     if (tab === "kpis" && kpis.length === 0) fetchKpis();
//     if (tab === "leaveBalances" && leaveBalances.length === 0) fetchLeaveBalances();
//     if (tab === "leaveRequests" && leaveRequests.length === 0) fetchLeaveRequests();
//     if (tab === "roles" && roles.length === 0) fetchRoles();
//     if (tab === "skills" && skills.length === 0) fetchSkills();
//   };

//   // Handle edit
//   const handleEdit = (employee, setFormMode, setEditEmpId, setFormData, setCurrentPhoto, setPhotoPreview, setShowForm) => {
//     setFormMode("edit");
//     setEditEmpId(employee.empId);
//     setFormData({
//       empName: employee.empName,
//       empdesignation: employee.empdesignation,
//       empemail: employee.empemail,
//       empphone: employee.empphone,
//       empdepartmentId: employee.empdepartmentId || "",
//       empType: employee.empType,
//       empprofilePhotoFile: null,
//       empisActive: employee.empisActive,
//     });
//     setCurrentPhoto(employee.empprofilePhoto ? `${baseUrl}${employee.empprofilePhoto}` : null);
//     setPhotoPreview(null);
//     setShowForm(true);
//   };

//   // Handle delete
//   const handleDelete = (empId, changedByEmpId, token, setConfirmBox, setAlert, callback) => {
//     setConfirmBox({
//       title: "Confirm Delete",
//       message: "Are you sure you want to delete this employee?",
//       onConfirm: async () => {
//         try {
//           const response = await axios.delete(`${baseUrl}employee/${empId}?changedByEmpId=${changedByEmpId}`, {
//             headers: { Authorization: `Bearer ${token}` },
//           });
//           setAlert({ title: "Success", message: response.data.message || "Employee deleted successfully." });
//           callback();
//         } catch (err) {
//           setAlert({ title: "Error", message: err.response?.data?.message || "Failed to delete employee." });
//         } finally {
//           setConfirmBox(null);
//         }
//       },
//       onCancel: () => setConfirmBox(null),
//     });
//   };

//   useEffect(() => {
//     fetchEmployee();
//     fetchDepartments();
//     fetchAvailableRoles();
//     fetchAvailableSkills();
//   }, [empId]);

//   useEffect(() => {
//     if (activeTab === "kpis") fetchKpis();
//   }, [kpiFilters]);

//   useEffect(() => {
//     if (activeTab === "leaveBalances") fetchLeaveBalances();
//   }, [leaveBalanceYear]);

//   useEffect(() => {
//     if (activeTab === "leaveRequests") fetchLeaveRequests();
//   }, [leaveRequestFilters]);

//   if (loading.profile) return <p className="kpi-360-employeedetails-loading">Loading...</p>;
//   if (error) return <p className="kpi-360-employeedetails-error">{error}</p>;
//   if (!employee) return <p className="kpi-360-employeedetails-error">Employee not found.</p>;

//   return (
//     <div className="kpi-360-employeedetails-container">
//       <div className="kpi-360-employeedetails-header">
//         <h1 className="kpi-360-employeedetails-title">Employee Details</h1>
//         <button
//           className="kpi-360-employeedetails-back-btn"
//           onClick={() => navigate("/employee")}
//         >
//           Back to Directory
//         </button>
//       </div>

//       <div className="kpi-360-employeedetails-tabs">
//         {["profile", "trainings", "kpis", "leaveBalances", "leaveRequests", "roles", "skills"].map((tab) => (
//           <button
//             key={tab}
//             className={`kpi-360-employeedetails-tab ${activeTab === tab ? "active" : ""}`}
//             onClick={() => handleTabChange(tab)}
//           >
//             {tab.charAt(0).toUpperCase() + tab.slice(1).replace(/([A-Z])/g, " $1")}
//           </button>
//         ))}
//       </div>

//       <div className="kpi-360-employeedetails-content">
//         {activeTab === "profile" && (
//           <div className="kpi-360-employeedetails-profile">
//             <div className="kpi-360-employeedetails-photo-section">
//               {employee.empprofilePhoto ? (
//                 <img
//                   src={`${baseUrl}${employee.empprofilePhoto}`}
//                   alt={employee.empName}
//                   className="kpi-360-employeedetails-photo"
//                 />
//               ) : (
//                 <div className="kpi-360-employeedetails-photo-placeholder">
//                   {employee.empName?.charAt(0) || "👤"}
//                 </div>
//               )}
//             </div>
//             <div className="kpi-360-employeedetails-info">
//               <div className="kpi-360-employeedetails-field">
//                 <label>Full Name:</label>
//                 <span>{employee.empName}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Designation:</label>
//                 <span>{employee.empdesignation || "N/A"}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Email:</label>
//                 <span>{employee.empemail}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Phone:</label>
//                 <span>{employee.empphone || "N/A"}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Department:</label>
//                 <span>
//                   {departments.find((d) => d.deptId === employee.empdepartmentId)?.deptName || "N/A"}
//                 </span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Company:</label>
//                 <span>{employee.empcompanyName || "N/A"}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Joined On:</label>
//                 <span>{new Date(employee.empdateJoined).toLocaleDateString()}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Status:</label>
//                 <span className={`kpi-360-employeedetails-status ${employee.empisActive ? "active" : "inactive"}`}>
//                   {employee.empisActive ? "Active" : "Inactive"}
//                 </span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Type:</label>
//                 <span>{employee.empType}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Last Login:</label>
//                 <span>{employee.emplastLogin ? new Date(employee.emplastLogin).toLocaleString() : "N/A"}</span>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Online:</label>
//                 <span>{employee.empisOnline ? "Yes" : "No"}</span>
//               </div>
//               {isAdmin && (
//                 <div className="kpi-360-employeedetails-actions">
//                   <button
//                     title="Edit"
//                     onClick={() =>
//                       handleEdit(
//                         employee,
//                         setFormMode,
//                         setEditEmpId,
//                         setFormData,
//                         setCurrentPhoto,
//                         setPhotoPreview,
//                         setShowForm
//                       )
//                     }
//                     className="kpi-360-employeedetails-edit-btn"
//                   >
//                     ✏️ Edit
//                   </button>
//                   <button
//                     title="Delete"
//                     onClick={() =>
//                       handleDelete(empId, changedByEmpId, token, setConfirmBox, setAlert, () => navigate("/employee"))
//                     }
//                     className="kpi-360-employeedetails-delete-btn"
//                   >
//                     🗑️ Delete
//                   </button>
//                 </div>
//               )}
//             </div>
//           </div>
//         )}

//         {activeTab === "trainings" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>Trainings</h2>
//             {loading.trainings ? (
//               <p>Loading trainings...</p>
//             ) : trainings.length === 0 ? (
//               <p>No trainings found.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>Course Name</th>
//                     <th>Provider</th>
//                     <th>Completion Date</th>
//                     <th>Score</th>
//                     <th>Feedback</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {trainings.map((t) => (
//                     <tr key={t.trainingId}>
//                       <td>{t.courseName}</td>
//                       <td>{t.provider || "N/A"}</td>
//                       <td>{t.completionDate ? new Date(t.completionDate).toLocaleDateString() : "N/A"}</td>
//                       <td>{t.score || "N/A"}</td>
//                       <td>{t.feedback || "N/A"}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}

//         {activeTab === "kpis" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>KPIs</h2>
//             <div className="kpi-360-employeedetails-filters">
//               <input
//                 type="date"
//                 value={kpiFilters.startDate}
//                 onChange={(e) => setKpiFilters((prev) => ({ ...prev, startDate: e.target.value }))}
//                 placeholder="Start Date"
//               />
//               <input
//                 type="date"
//                 value={kpiFilters.endDate}
//                 onChange={(e) => setKpiFilters((prev) => ({ ...prev, endDate: e.target.value }))}
//                 placeholder="End Date"
//               />
//             </div>
//             {loading.kpis ? (
//               <p>Loading KPIs...</p>
//             ) : kpis.length === 0 ? (
//               <p>No KPIs found.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>KPI Name</th>
//                     <th>Category</th>
//                     <th>Target</th>
//                     <th>Achieved</th>
//                     <th>Progress (%)</th>
//                     <th>Period</th>
//                     <th>Status</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {kpis.map((k) => (
//                     <tr key={k.empKpiId}>
//                       <td>{k.kpiName}</td>
//                       <td>{k.kpiCategory || "N/A"}</td>
//                       <td>{k.targetValue}</td>
//                       <td>{k.achievedValue || "N/A"}</td>
//                       <td>{k.progressPercentage || "N/A"}</td>
//                       <td>
//                         {k.periodStart && k.periodEnd
//                           ? `${new Date(k.periodStart).toLocaleDateString()} - ${new Date(k.periodEnd).toLocaleDateString()}`
//                           : "N/A"}
//                       </td>
//                       <td>{k.status}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}

//         {activeTab === "leaveBalances" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>Leave Balances</h2>
//             <div className="kpi-360-employeedetails-filters">
//               <input
//                 type="number"
//                 value={leaveBalanceYear}
//                 onChange={(e) => setLeaveBalanceYear(Number(e.target.value))}
//                 placeholder="Year"
//                 min="2000"
//                 max="2099"
//               />
//             </div>
//             {loading.leaveBalances ? (
//               <p>Loading leave balances...</p>
//             ) : leaveBalances.length === 0 ? (
//               <p>No leave balances found.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>Leave Type</th>
//                     <th>Year</th>
//                     <th>Balance</th>
//                     <th>Accrued</th>
//                     <th>Used</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {leaveBalances.map((lb) => (
//                     <tr key={lb.balanceId}>
//                       <td>{lb.leaveType}</td>
//                       <td>{lb.year}</td>
//                       <td>{lb.balance}</td>
//                       <td>{lb.accrued}</td>
//                       <td>{lb.used}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}

//         {activeTab === "leaveRequests" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>Leave Requests</h2>
//             <div className="kpi-360-employeedetails-filters">
//               <input
//                 type="date"
//                 value={leaveRequestFilters.startDate}
//                 onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, startDate: e.target.value }))}
//                 placeholder="Start Date"
//               />
//               <input
//                 type="date"
//                 value={leaveRequestFilters.endDate}
//                 onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, endDate: e.target.value }))}
//                 placeholder="End Date"
//               />
//             </div>
//             {loading.leaveRequests ? (
//               <p>Loading leave requests...</p>
//             ) : leaveRequests.length === 0 ? (
//               <p>No leave requests found.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>Leave Type</th>
//                     <th>Start Date</th>
//                     <th>End Date</th>
//                     <th>Status</th>
//                     <th>Applied On</th>
//                     <th>Reason</th>
//                     <th>Approved By</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {leaveRequests.map((lr) => (
//                     <tr key={lr.leaveId}>
//                       <td>{lr.leaveType}</td>
//                       <td>{new Date(lr.startDate).toLocaleDateString()}</td>
//                       <td>{new Date(lr.endDate).toLocaleDateString()}</td>
//                       <td>{lr.status}</td>
//                       <td>{new Date(lr.appliedOn).toLocaleDateString()}</td>
//                       <td>{lr.reason || "N/A"}</td>
//                       <td>{lr.approvedByName || "N/A"}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}

//         {activeTab === "roles" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>Roles</h2>
//             {isAdmin && (
//               <form onSubmit={handleAssignRole} className="kpi-360-employeedetails-role-form">
//                 <div className="kpi-360-employeedetails-field">
//                   <label>Assign Role</label>
//                   <select
//                     name="roleId"
//                     value={roleFormData.roleId}
//                     onChange={handleRoleChange}
//                     required
//                   >
//                     <option value="">Select Role</option>
//                     {availableRoles.map((role) => (
//                       <option key={role.roleId} value={role.roleId}>{role.roleName}</option>
//                     ))}
//                   </select>
//                 </div>
//                 <button type="submit" className="kpi-360-employeedetails-save-btn">
//                   Assign Role
//                 </button>
//               </form>
//             )}
//             {loading.roles ? (
//               <p>Loading roles...</p>
//             ) : roles.length === 0 ? (
//               <p>No roles assigned.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>Role Name</th>
//                     <th>Description</th>
//                     {isAdmin && <th>Action</th>}
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {roles.map((role) => (
//                     <tr key={role.roleId}>
//                       <td>{role.roleName}</td>
//                       <td>{role.description || "N/A"}</td>
//                       {isAdmin && (
//                         <td>
//                           <button
//                             title="Remove Role"
//                             onClick={() => handleRemoveRole(role.roleId)}
//                             className="kpi-360-employeedetails-delete-btn"
//                           >
//                             🗑️
//                           </button>
//                         </td>
//                       )}
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}

//         {activeTab === "skills" && (
//           <div className="kpi-360-employeedetails-section">
//             <h2>Skills</h2>
//             {isAdmin && (
//               <form onSubmit={handleSaveSkill} className="kpi-360-employeedetails-skill-form">
//                 <div className="kpi-360-employeedetails-field">
//                   <label>Skill Name</label>
//                   <input
//                     type="text"
//                     name="skillName"
//                     value={skillFormData.skillName}
//                     onChange={handleSkillChange}
//                     required
//                   />
//                 </div>
//                 <div className="kpi-360-employeedetails-field">
//                   <label>Proficiency</label>
//                   <select
//                     name="proficiency"
//                     value={skillFormData.proficiency}
//                     onChange={handleSkillChange}
//                     required
//                   >
//                     <option value="BEGINNER">Beginner</option>
//                     <option value="INTERMEDIATE">Intermediate</option>
//                     <option value="ADVANCED">Advanced</option>
//                   </select>
//                 </div>
//                 <button type="submit" className="kpi-360-employeedetails-save-btn">
//                   Add Skill
//                 </button>
//               </form>
//             )}
//             {loading.skills ? (
//               <p>Loading skills...</p>
//             ) : skills.length === 0 ? (
//               <p>No skills assigned.</p>
//             ) : (
//               <table className="kpi-360-employeedetails-table">
//                 <thead>
//                   <tr>
//                     <th>Skill Name</th>
//                     <th>Proficiency</th>
//                     {isAdmin && <th>Action</th>}
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {skills.map((skill) => (
//                     <tr key={skill.skillId}>
//                       <td>{skill.skillName}</td>
//                       <td>{skill.proficiency}</td>
//                       {isAdmin && (
//                         <td>
//                           <button
//                             title="Remove Skill"
//                             onClick={() => handleRemoveSkill(skill.skillId)}
//                             className="kpi-360-employeedetails-delete-btn"
//                           >
//                             🗑️
//                           </button>
//                         </td>
//                       )}
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         )}
//       </div>

//       {showForm && (
//         <div className="kpi-360-employeedetails-form-overlay">
//           <div className="kpi-360-employeedetails-form-box">
//             <h2>Edit Employee</h2>
//             <form onSubmit={handleSave}>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Full Name</label>
//                 <input
//                   type="text"
//                   name="empName"
//                   value={formData.empName}
//                   onChange={handleChange}
//                   required
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Designation</label>
//                 <input
//                   type="text"
//                   name="empdesignation"
//                   value={formData.empdesignation}
//                   onChange={handleChange}
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Email</label>
//                 <input
//                   type="email"
//                   name="empemail"
//                   value={formData.empemail}
//                   onChange={handleChange}
//                   required
//                   disabled
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Phone</label>
//                 <input
//                   type="tel"
//                   name="empphone"
//                   value={formData.empphone}
//                   onChange={handleChange}
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Department</label>
//                 <select
//                   name="empdepartmentId"
//                   value={formData.empdepartmentId}
//                   onChange={handleChange}
//                 >
//                   <option value="">None</option>
//                   {departments.map((dept) => (
//                     <option key={dept.deptId} value={dept.deptId}>
//                       {dept.deptName}
//                     </option>
//                   ))}
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Employee Type</label>
//                 <select
//                   name="empType"
//                   value={formData.empType}
//                   onChange={handleChange}
//                   required
//                 >
//                   <option value="FULL_TIME">Full Time</option>
//                   <option value="PART_TIME">Part Time</option>
//                   <option value="CONTRACTOR">Contractor</option>
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Status</label>
//                 <select
//                   name="empisActive"
//                   value={formData.empisActive}
//                   onChange={handleChange}
//                 >
//                   <option value={true}>Active</option>
//                   <option value={false}>Inactive</option>
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Profile Photo</label>
//                 <input
//                   type="file"
//                   name="empprofilePhotoFile"
//                   onChange={handleChange}
//                   accept="image/*"
//                   className="kpi-360-employeedetails-file-input"
//                 />
//                 {photoPreview && (
//                   <div className="kpi-360-employeedetails-photo-preview">
//                     <p>Preview</p>
//                     <img
//                       src={photoPreview}
//                       alt="Preview"
//                       className="kpi-360-employeedetails-preview-img"
//                     />
//                   </div>
//                 )}
//                 {currentPhoto && !photoPreview && (
//                   <div className="kpi-360-employeedetails-photo-preview">
//                     <p>Current Photo</p>
//                     <img
//                       src={currentPhoto}
//                       alt="Current Profile"
//                       className="kpi-360-employeedetails-preview-img"
//                     />
//                   </div>
//                 )}
//               </div>
//               <div className="kpi-360-employeedetails-actions">
//                 <button
//                   type="button"
//                   onClick={() => {
//                     setShowForm(false);
//                     setFormData({
//                       empName: "",
//                       empdesignation: "",
//                       empemail: "",
//                       empphone: "",
//                       empdepartmentId: "",
//                       empType: "FULL_TIME",
//                       empprofilePhotoFile: null,
//                       empisActive: true,
//                     });
//                     setPhotoPreview(null);
//                     setCurrentPhoto(null);
//                   }}
//                   className="kpi-360-employeedetails-cancel-btn"
//                 >
//                   Cancel
//                 </button>
//                 <button
//                   type="submit"
//                   className="kpi-360-employeedetails-save-btn"
//                 >
//                   Save
//                 </button>
//               </div>
//             </form>
//           </div>
//         </div>
//       )}

//       {alert && <AlertBox title={alert.title} message={alert.message} onClose={() => setAlert(null)} />}
//       {confirmBox && <ConfirmationBox {...confirmBox} />}
//     </div>
//   );
// };

// export default EmployeeDetails;