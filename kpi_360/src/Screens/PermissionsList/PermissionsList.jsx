import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./PermissionsList.css";

const PermissionsList = () => {
  const [permissions, setPermissions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [search, setSearch] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add");
  const [formData, setFormData] = useState({
    permissionName: "",
    permissionDescription: "",
    category: "",
  });
  const [editPermissionId, setEditPermissionId] = useState(null);

  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const token = sessionStorage.getItem("accessToken");

  const fetchPermissions = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await axios.get(`${baseUrl}permissions`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setPermissions(response.data);
    } catch (err) {
      setError("Failed to load permissions.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPermissions();
  }, [token]);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      let response;
      if (formMode === "add") {
        response = await axios.post(`${baseUrl}permissions`, formData, {
          headers: { Authorization: `Bearer ${token}` },
        });
      } else if (formMode === "edit" && editPermissionId) {
        response = await axios.put(`${baseUrl}permissions/${editPermissionId}`, formData, {
          headers: { Authorization: `Bearer ${token}` },
        });
      }
      setAlert({ title: "Success", message: "Permission saved successfully." });
      setShowForm(false);
      setFormData({ permissionName: "", permissionDescription: "", category: "" });
      fetchPermissions();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save permission." });
    }
  };

  const handleEdit = (permission) => {
    setFormMode("edit");
    setEditPermissionId(permission.permissionId);
    setFormData({
      permissionName: permission.permissionName,
      permissionDescription: permission.permissionDescription,
      category: permission.category,
    });
    setShowForm(true);
  };

  const handleDelete = (permissionId) => {
    setConfirmBox({
      title: "Confirm Deletion",
      message: "Are you sure you want to delete this permission? This action is permanent.",
      onConfirm: async () => {
        try {
          await axios.delete(`${baseUrl}permissions/${permissionId}`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          setAlert({ title: "Success", message: "Permission deleted successfully." });
          fetchPermissions();
          setConfirmBox(null);
        } catch (err) {
          setAlert({ title: "Error", message: err.response?.data?.message || "Failed to delete permission." });
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  const filteredPermissions = permissions.filter(permission => 
    permission.permissionName.toLowerCase().includes(search.toLowerCase()) ||
    permission.category.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <p className="kpi-360-permissionlist-crud-loading">Loading...</p>;
  if (error) return <p className="kpi-360-permissionlist-crud-error">{error}</p>;

  return (
    <div className="kpi-360-permissionlist-crud-container">
      <div className="kpi-360-permissionlist-crud-header">
        <h1 className="kpi-360-permissionlist-crud-title">Permission Management</h1>
        <button
          className="kpi-360-permissionlist-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({ permissionName: "", permissionDescription: "", category: "" });
            setShowForm(true);
          }}
        >
          + Create Permission
        </button>
      </div>

      <div className="kpi-360-permissionlist-crud-controls">
        <input
          type="text"
          placeholder="Search permissions..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="kpi-360-permissionlist-crud-search"
        />
      </div>

      <div className="kpi-360-permissionlist-crud-table-wrapper">
        <table className="kpi-360-permissionlist-crud-table">
          <thead>
            <tr>
              <th>Permission ID</th>
              <th>Permission Name</th>
              <th>Description</th>
              <th>Category</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {filteredPermissions.map((perm) => (
              <tr key={perm.permissionId}>
                <td>{perm.permissionId}</td>
                <td>{perm.permissionName}</td>
                <td>{perm.permissionDescription}</td>
                <td>{perm.category}</td>
                <td className="kpi-360-permissionlist-crud-actions">
                  <button title="Edit" onClick={() => handleEdit(perm)}>✏️</button>
                  <button title="Delete" onClick={() => handleDelete(perm.permissionId)}>🗑️</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showForm && (
        <div className="kpi-360-permissionlist-crud-form-overlay">
          <div className="kpi-360-permissionlist-crud-form-box">
            <h2>{formMode === "add" ? "Add Permission" : "Edit Permission"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-permissionlist-crud-field">
                <label>Permission Name</label>
                <input
                  type="text"
                  name="permissionName"
                  value={formData.permissionName}
                  onChange={(e) => setFormData({ ...formData, permissionName: e.target.value })}
                  required
                />
              </div>
              <div className="kpi-360-permissionlist-crud-field">
                <label>Description</label>
                <textarea
                  name="permissionDescription"
                  value={formData.permissionDescription}
                  onChange={(e) => setFormData({ ...formData, permissionDescription: e.target.value })}
                  rows="3"
                ></textarea>
              </div>
              <div className="kpi-360-permissionlist-crud-field">
                <label>Category (Module)</label>
                <input
                  type="text"
                  name="category"
                  value={formData.category}
                  onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                />
              </div>
              <div className="kpi-360-permissionlist-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-permissionlist-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-permissionlist-crud-save-btn">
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

export default PermissionsList;