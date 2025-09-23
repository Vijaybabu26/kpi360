import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConformationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./SkillManagement.css";

const SkillManagement = () => {
  const [skills, setSkills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // search + pagination
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);

  // modal + form
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add"); // add | edit
  const [formData, setFormData] = useState({
    skillName: "",
    category: "",
    skillisActive: true, // Default to true for new skills
  });
  const [editSkillId, setEditSkillId] = useState(null);

  // alert + confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchSkills = async () => {
    setLoading(true);
    setError(null);

    if (!companyId || !token) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(
        `${baseUrl}company/${companyId}/skills`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setSkills(response.data.data || []);
    } catch (err) {
      console.error(err);
      setError("Failed to load skills.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSkills();
  }, []);

  // form change handler
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    // Handle checkbox input differently
    setFormData((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  // Add/Edit Skill
  const handleSave = async (e) => {
    e.preventDefault();
    try {
      if (formMode === "add") {
        const payload = {
          skillName: formData.skillName,
          category: formData.category,
          skillisActive: formData.skillisActive,
        };

        await axios.post(
          `${baseUrl}company/${companyId}/skills`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Skill created successfully." });
      } else if (formMode === "edit" && editSkillId) {
        const payload = {
          skillName: formData.skillName,
          category: formData.category,
          skillisActive: formData.skillisActive,
        };

        await axios.put(
          `${baseUrl}company/${companyId}/skills/${editSkillId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Skill updated successfully." });
      }

      setShowForm(false);
      fetchSkills();
    } catch (err) {
      console.error(err);
      setAlert({ title: "Error", message: "Failed to save skill." });
    }
  };

  // Delete Skill
  const handleDelete = (skillId) => {
    setConfirmBox({
      title: "Delete Skill",
      message: "Are you sure you want to delete this skill?",
      onConfirm: async () => {
        try {
          await axios.delete(
            `${baseUrl}company/${companyId}/skills/${skillId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Deleted", message: "Skill deleted successfully." });
          fetchSkills();
        } catch (err) {
          console.error(err);
          setAlert({ title: "Error", message: "Failed to delete skill." });
        }
        setConfirmBox(null);
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Pagination + Search
  const filteredSkills = skills.filter((skill) =>
    skill.skillName.toLowerCase().includes(search.toLowerCase())
  );
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentSkills = filteredSkills.slice(
    indexOfFirst,
    indexOfLast
  );
  const totalPages = Math.ceil(filteredSkills.length / entriesPerPage);

  if (loading) {
    return <p className="kpi-360-skill-crud-loading">Loading...</p>;
  }

  if (error) {
    return <p className="kpi-360-skill-crud-error">{error}</p>;
  }

  return (
    <div className="kpi-360-skill-crud-container">
      <div className="kpi-360-skill-crud-header">
        <h1 className="kpi-360-skill-crud-title">Skill Management</h1>
        <button
          className="kpi-360-skill-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({ skillName: "", category: "", skillisActive: true });
            setShowForm(true);
          }}
        >
          + Create Skill
        </button>
      </div>

      {/* Search */}
      <div className="kpi-360-skill-crud-search-wrapper">
        <input
          type="text"
          placeholder="Search Skill"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
          className="kpi-360-skill-crud-search"
        />
      </div>

      {/* Table */}
      <div className="kpi-360-skill-crud-table-wrapper">
        <table className="kpi-360-skill-crud-table">
          <thead>
            <tr>
              <th>Skill Name</th>
              <th>Category</th>
              <th>Status</th>
              <th>Created On</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {currentSkills.map((skill) => (
              <tr key={skill.skillId}>
                <td>{skill.skillName}</td>
                <td>{skill.category}</td>
                <td>{skill.skillisActive ? "Active" : "Inactive"}</td>
                <td>{new Date(skill.skillcreatedOn).toLocaleDateString()}</td>
                <td className="kpi-360-skill-crud-actions">
                  <button
                    title="Edit"
                    onClick={() => {
                      setFormMode("edit");
                      setEditSkillId(skill.skillId);
                      setFormData({
                        skillName: skill.skillName,
                        category: skill.category,
                        skillisActive: skill.skillisActive,
                      });
                      setShowForm(true);
                    }}
                  >
                    ✏️
                  </button>
                  <button
                    title="Delete"
                    onClick={() => handleDelete(skill.skillId)}
                  >
                    🗑️
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Pagination */}
      <div className="kpi-360-skill-crud-footer">
        <div className="kpi-360-skill-crud-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => {
              setEntriesPerPage(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="kpi-360-skill-crud-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-skill-crud-pagination">
          {[...Array(totalPages)].map((_, index) => (
            <button
              key={index}
              onClick={() => setCurrentPage(index + 1)}
              className={`kpi-360-skill-crud-page-btn ${
                currentPage === index + 1 ? "active" : ""
              }`}
            >
              {index + 1}
            </button>
          ))}
        </div>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <div className="kpi-360-skill-crud-form-overlay">
          <div className="kpi-360-skill-crud-form-box">
            <h2>{formMode === "add" ? "Add Skill" : "Edit Skill"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-skill-crud-field">
                <label>Skill Name</label>
                <input
                  type="text"
                  name="skillName"
                  value={formData.skillName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-skill-crud-field">
                <label>Category</label>
                <input
                  type="text"
                  name="category"
                  value={formData.category}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-skill-crud-field kpi-360-skill-crud-checkbox-wrapper">
                <label>Active Status</label>
                <input
                  type="checkbox"
                  name="skillisActive"
                  checked={formData.skillisActive}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-skill-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-skill-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-skill-crud-save-btn">
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Alert + Confirmation */}
      {alert && (
        <AlertBox
          title={alert.title}
          message={alert.message}
          onClose={() => setAlert(null)}
        />
      )}
      {confirmBox && (
        <ConformationBox
          title={confirmBox.title}
          message={confirmBox.message}
          onConfirm={confirmBox.onConfirm}
          onCancel={confirmBox.onCancel}
        />
      )}
    </div>
  );
};

export default SkillManagement;