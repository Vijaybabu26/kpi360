import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./RolesList.css";

const RolesList = () => {
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [search, setSearch] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add");
  const [formData, setFormData] = useState({
    roleName: "",
    roleDescription: "",
    isAdmin: false,
    isActive: true,
  });
  const [editRoleId, setEditRoleId] = useState(null);

  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchRoles = async () => {
    if (!companyId || !token) return;
    setLoading(true);
    setError(null);
    try {
      const response = await axios.get(`${baseUrl}roles?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setRoles(response.data);
    } catch (err) {
      setError("Failed to load roles.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRoles();
  }, [companyId, token]);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      let response;
      if (formMode === "add") {
        const payload = { ...formData, companyId: Number(companyId) };
        response = await axios.post(`${baseUrl}roles`, payload, {
          headers: { Authorization: `Bearer ${token}` },
        });
      } else if (formMode === "edit" && editRoleId) {
        response = await axios.put(`${baseUrl}roles/${editRoleId}`, formData, {
          headers: { Authorization: `Bearer ${token}` },
        });
      }
      setAlert({ title: "Success", message: "Role saved successfully." });
      setShowForm(false);
      setFormData({ roleName: "", roleDescription: "", isAdmin: false, isActive: true });
      fetchRoles();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save role." });
    }
  };

  const handleEdit = (role) => {
    setFormMode("edit");
    setEditRoleId(role.roleId);
    setFormData({
      roleName: role.roleName,
      roleDescription: role.roleDescription,
      isAdmin: role.isAdmin,
      isActive: role.isActive,
    });
    setShowForm(true);
  };

  const handleDelete = (roleId) => {
    setConfirmBox({
      title: "Confirm Deletion",
      message: "Are you sure you want to delete this role?",
      onConfirm: async () => {
        try {
          await axios.delete(`${baseUrl}roles/${roleId}`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          setAlert({ title: "Success", message: "Role deleted successfully." });
          fetchRoles();
          setConfirmBox(null);
        } catch (err) {
          setAlert({ title: "Error", message: err.response?.data?.message || "Failed to delete role." });
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  const filteredRoles = roles.filter(role => 
    role.roleName.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <p className="kpi-360-rolelist-crud-loading">Loading...</p>;
  if (error) return <p className="kpi-360-rolelist-crud-error">{error}</p>;

  return (
    <div className="kpi-360-rolelist-crud-container">
      <div className="kpi-360-rolelist-crud-header">
        <h1 className="kpi-360-rolelist-crud-title">Role Management</h1>
        <button
          className="kpi-360-rolelist-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({ roleName: "", roleDescription: "", isAdmin: false, isActive: true });
            setShowForm(true);
          }}
        >
          + Create Role
        </button>
      </div>

      <div className="kpi-360-rolelist-crud-controls">
        <input
          type="text"
          placeholder="Search roles..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="kpi-360-rolelist-crud-search"
        />
      </div>

      <div className="kpi-360-rolelist-crud-table-wrapper">
        <table className="kpi-360-rolelist-crud-table">
          <thead>
            <tr>
              <th>Role ID</th>
              <th>Role Name</th>
              <th>Description</th>
              <th>Admin Status</th>
              <th>Active Status</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {filteredRoles.map((role) => (
              <tr key={role.roleId}>
                <td>{role.roleId}</td>
                <td>{role.roleName}</td>
                <td>{role.roleDescription}</td>
                <td>{role.isAdmin ? "Yes" : "No"}</td>
                <td>{role.isActive ? "Active" : "Inactive"}</td>
                <td className="kpi-360-rolelist-crud-actions">
                  <button title="Edit" onClick={() => handleEdit(role)}>✏️</button>
                  <button title="Delete" onClick={() => handleDelete(role.roleId)}>🗑️</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showForm && (
        <div className="kpi-360-rolelist-crud-form-overlay">
          <div className="kpi-360-rolelist-crud-form-box">
            <h2>{formMode === "add" ? "Add Role" : "Edit Role"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-rolelist-crud-field">
                <label>Role Name</label>
                <input
                  type="text"
                  name="roleName"
                  value={formData.roleName}
                  onChange={(e) => setFormData({ ...formData, roleName: e.target.value })}
                  required
                />
              </div>
              <div className="kpi-360-rolelist-crud-field">
                <label>Description</label>
                <textarea
                  name="roleDescription"
                  value={formData.roleDescription}
                  onChange={(e) => setFormData({ ...formData, roleDescription: e.target.value })}
                  rows="3"
                ></textarea>
              </div>
              <div className="kpi-360-rolelist-crud-field checkbox-field">
                <label>
                  <input
                    type="checkbox"
                    name="isAdmin"
                    checked={formData.isAdmin}
                    onChange={(e) => setFormData({ ...formData, isAdmin: e.target.checked })}
                  />
                  Is Admin
                </label>
              </div>
              <div className="kpi-360-rolelist-crud-field">
                <label>Status</label>
                <select
                  name="isActive"
                  value={formData.isActive}
                  onChange={(e) => setFormData({ ...formData, isActive: e.target.value === "true" })}
                >
                  <option value={true}>Active</option>
                  <option value={false}>Inactive</option>
                </select>
              </div>
              <div className="kpi-360-rolelist-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-rolelist-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-rolelist-crud-save-btn">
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

export default RolesList;