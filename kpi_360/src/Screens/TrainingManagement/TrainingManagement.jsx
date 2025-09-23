import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConformationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./TrainingManagement.css";

const TrainingManagement = () => {
  const [trainings, setTrainings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Search + Pagination
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);

  // Modal + Form
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add"); // add | edit
  const [formData, setFormData] = useState({
    courseName: "",
    provider: "",
    description: "",
    durationHours: "",
  });
  const [editTrainingId, setEditTrainingId] = useState(null);

  // Alert + Confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchTrainings = async () => {
    setLoading(true);
    setError(null);

    if (!companyId || !token) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(
        `${baseUrl}courses/company/${companyId}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setTrainings(response.data || []);
    } catch (err) {
      console.error(err);
      setError("Failed to load training courses.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTrainings();
  }, []);

  // Form change handler
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Add/Edit Training
  const handleSave = async (e) => {
    e.preventDefault();
    try {
      if (formMode === "add") {
        const payload = {
          courseName: formData.courseName,
          provider: formData.provider,
          description: formData.description,
          durationHours: Number(formData.durationHours),
        };

        await axios.post(
          `${baseUrl}courses/company/${companyId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Training course created successfully." });
      } else if (formMode === "edit" && editTrainingId) {
        const trainingToEdit = trainings.find((t) => t.trainingId === editTrainingId);

        const payload = {
          courseName: formData.courseName,
          provider: formData.provider,
          description: formData.description,
          durationHours: Number(formData.durationHours),
        };

        await axios.put(
          `${baseUrl}courses/${editTrainingId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Training course updated successfully." });
      }

      setShowForm(false);
      fetchTrainings();
    } catch (err) {
      console.error(err);
      setAlert({ title: "Error", message: "Failed to save training course." });
    }
  };

  // Delete Training
  const handleDelete = (trainingId) => {
    setConfirmBox({
      title: "Delete Training Course",
      message: "Are you sure you want to delete this training course?",
      onConfirm: async () => {
        try {
          await axios.delete(
            `${baseUrl}courses/${trainingId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Deleted", message: "Training course deleted successfully." });
          fetchTrainings();
        } catch (err) {
          console.error(err);
          setAlert({ title: "Error", message: "Failed to delete training course." });
        }
        setConfirmBox(null);
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Pagination + Search
  const filteredTrainings = trainings.filter((training) =>
    training.courseName.toLowerCase().includes(search.toLowerCase())
  );
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentTrainings = filteredTrainings.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(filteredTrainings.length / entriesPerPage);

  if (loading) {
    return <p className="kpi-360-training-crud-loading">Loading...</p>;
  }

  if (error) {
    return <p className="kpi-360-training-crud-error">{error}</p>;
  }

  return (
    <div className="kpi-360-training-crud-container">
      <div className="kpi-360-training-crud-header">
        <h1 className="kpi-360-training-crud-title">Training Management</h1>
        <button
          className="kpi-360-training-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({
              courseName: "",
              provider: "",
              description: "",
              durationHours: "",
            });
            setShowForm(true);
          }}
        >
          + Create Training
        </button>
      </div>

      {/* Search */}
      <div className="kpi-360-training-crud-search-wrapper">
        <input
          type="text"
          placeholder="Search Training Course"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
          className="kpi-360-training-crud-search"
        />
      </div>

      {/* Table */}
      <div className="kpi-360-training-crud-table-wrapper">
        <table className="kpi-360-training-crud-table">
          <thead>
            <tr>
              <th>Course Name</th>
              <th>Provider</th>
              <th>Description</th>
              <th>Duration (Hours)</th>
              <th>Created On</th>
              <th>Updated On</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {currentTrainings.map((training) => (
              <tr key={training.trainingId}>
                <td>{training.courseName}</td>
                <td>{training.provider || "N/A"}</td>
                <td>{training.description || "N/A"}</td>
                <td>{training.durationHours}</td>
                <td>{new Date(training.createdOn).toLocaleDateString()}</td>
                <td>{new Date(training.updatedOn).toLocaleDateString()}</td>
                <td className="kpi-360-training-crud-actions">
                  <button
                    title="Edit"
                    onClick={() => {
                      setFormMode("edit");
                      setEditTrainingId(training.trainingId);
                      setFormData({
                        courseName: training.courseName,
                        provider: training.provider || "",
                        description: training.description || "",
                        durationHours: training.durationHours || "",
                      });
                      setShowForm(true);
                    }}
                  >
                    ✏️
                  </button>
                  <button
                    title="Delete"
                    onClick={() => handleDelete(training.trainingId)}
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
      <div className="kpi-360-training-crud-footer">
        <div className="kpi-360-training-crud-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => {
              setEntriesPerPage(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="kpi-360-training-crud-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-training-crud-pagination">
          {[...Array(totalPages)].map((_, index) => (
            <button
              key={index}
              onClick={() => setCurrentPage(index + 1)}
              className={`kpi-360-training-crud-page-btn ${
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
        <div className="kpi-360-training-crud-form-overlay">
          <div className="kpi-360-training-crud-form-box">
            <h2>{formMode === "add" ? "Add Training Course" : "Edit Training Course"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-training-crud-field">
                <label>Course Name</label>
                <input
                  type="text"
                  name="courseName"
                  value={formData.courseName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-training-crud-field">
                <label>Provider</label>
                <input
                  type="text"
                  name="provider"
                  value={formData.provider}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-training-crud-field">
                <label>Description</label>
                <textarea
                  name="description"
                  value={formData.description}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-training-crud-field">
                <label>Duration (Hours)</label>
                <input
                  type="number"
                  name="durationHours"
                  value={formData.durationHours}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-training-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-training-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-training-crud-save-btn">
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

export default TrainingManagement;