import axios from "axios";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import AlertBox from "../../Components/Alertbox/Alertbox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./RoleDetail.css";

const RoleDetail = () => {
  const { roleId } = useParams();
  const [role, setRole] = useState(null);
  const [allPermissions, setAllPermissions] = useState([]);
  const [assignedPermissionIds, setAssignedPermissionIds] = useState(new Set());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [alert, setAlert] = useState(null);

  const token = sessionStorage.getItem("accessToken");

  useEffect(() => {
    const fetchRoleData = async () => {
      setLoading(true);
      setError(null);
      try {
        const [roleResponse, allPermissionsResponse, rolePermissionsResponse] = await Promise.all([
          axios.get(`${baseUrl}roles/${roleId}`, { headers: { Authorization: `Bearer ${token}` } }),
          axios.get(`${baseUrl}permissions`, { headers: { Authorization: `Bearer ${token}` } }),
          axios.get(`${baseUrl}role-permissions/${roleId}`, { headers: { Authorization: `Bearer ${token}` } }),
        ]);

        setRole(roleResponse.data);
        setAllPermissions(allPermissionsResponse.data);
        const assignedIds = new Set(rolePermissionsResponse.data.permissions.map(p => p.permissionId));
        setAssignedPermissionIds(assignedIds);

      } catch (err) {
        setError("Failed to load role details or permissions.");
        console.error("Fetch error:", err);
      } finally {
        setLoading(false);
      }
    };

    if (roleId && token) {
      fetchRoleData();
    }
  }, [roleId, token]);

  const handleCheckboxChange = (permissionId) => {
    setAssignedPermissionIds(prev => {
      const newSet = new Set(prev);
      if (newSet.has(permissionId)) {
        newSet.delete(permissionId);
      } else {
        newSet.add(permissionId);
      }
      return newSet;
    });
  };

  const handleSavePermissions = async () => {
    setLoading(true);
    try {
      await axios.put(`${baseUrl}role-permissions/${roleId}`, 
        { permissionIds: Array.from(assignedPermissionIds) },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setAlert({ title: "Success", message: "Permissions updated successfully." });
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to update permissions." });
    } finally {
      setLoading(false);
    }
  };

  const permissionsByCategory = allPermissions.reduce((acc, perm) => {
    const category = perm.category || "Uncategorized";
    if (!acc[category]) {
      acc[category] = [];
    }
    acc[category].push(perm);
    return acc;
  }, {});

  if (loading) return <p className="kpi-360-roledetail-loading">Loading...</p>;
  if (error) return <p className="kpi-360-roledetail-error">{error}</p>;
  if (!role) return <p className="kpi-360-roledetail-error">Role not found.</p>;

  return (
    <div className="kpi-360-roledetail-container">
      <div className="kpi-360-roledetail-header">
        <h1 className="kpi-360-roledetail-title">Manage Permissions for: {role.roleName}</h1>
        <button
          onClick={handleSavePermissions}
          className="kpi-360-roledetail-save-btn"
        >
          Save Permissions
        </button>
      </div>
      
      <p className="kpi-360-roledetail-description">{role.roleDescription}</p>

      <div className="kpi-360-roledetail-permissions-grid">
        {Object.keys(permissionsByCategory).map(category => (
          <div key={category} className="kpi-360-roledetail-category-box">
            <h3>{category}</h3>
            <ul className="kpi-360-roledetail-permission-list">
              {permissionsByCategory[category].map(perm => (
                <li key={perm.permissionId}>
                  <label>
                    <input
                      type="checkbox"
                      checked={assignedPermissionIds.has(perm.permissionId)}
                      onChange={() => handleCheckboxChange(perm.permissionId)}
                    />
                    {perm.permissionName}
                  </label>
                  <p className="kpi-360-roledetail-permission-description">{perm.permissionDescription}</p>
                </li>
              ))}
            </ul>
          </div>
        ))}
      </div>

      {alert && <AlertBox title={alert.title} message={alert.message} onClose={() => setAlert(null)} />}
    </div>
  );
};

export default RoleDetail;