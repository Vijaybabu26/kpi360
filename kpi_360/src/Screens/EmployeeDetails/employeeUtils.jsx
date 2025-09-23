// import axios from "axios";
// import { baseUrl } from "../../Components/StringConstants/CommonScript";

// // Edit employee handler
// export const handleEdit = (
//   emp,
//   setFormMode,
//   setEditEmpId,
//   setFormData,
//   setCurrentPhoto,
//   setPhotoPreview,
//   setShowForm
// ) => {
//   setFormMode("edit");
//   setEditEmpId(emp.empId);
//   setFormData({
//     empName: emp.empName,
//     empdesignation: emp.empdesignation,
//     empphone: emp.empphone,
//     empemail: emp.empemail,
//     empdepartmentId: emp.empdepartmentId || "",
//     empType: emp.empType,
//     empisActive: emp.empisActive,
//     empprofilePhotoFile: null,
//   });
//   setCurrentPhoto(emp.empprofilePhoto);
//   setPhotoPreview(null);
//   setShowForm(true);
// };

// // Delete employee handler
// export const handleDelete = (
//   empId,
//   changedByEmpId,
//   token,
//   setConfirmBox,
//   setAlert,
//   fetchEmployees
// ) => {
//   setConfirmBox({
//     title: "Delete Employee",
//     message: "Are you sure you want to delete this employee?",
//     onConfirm: async () => {
//       try {
//         const response = await axios.delete(
//           `${baseUrl}employee/${empId}?changedByEmpId=${changedByEmpId}`,
//           {
//             headers: { Authorization: `Bearer ${token}` },
//           }
//         );
//         setAlert({
//           title: "Deleted",
//           message: response.data.message || "Employee deleted successfully.",
//         });
//         fetchEmployees();
//       } catch (err) {
//         setAlert({
//           title: "Error",
//           message: err.response?.data?.message || "Failed to delete employee.",
//         });
//       }
//       setConfirmBox(null);
//     },
//     onCancel: () => setConfirmBox(null),
//   });
// };

import axios from "axios";
import { baseUrl } from "../../Components/StringConstants/CommonScript";

// Edit employee handler
export const handleEdit = (
  emp,
  setFormMode,
  setEditEmpId,
  setFormData,
  setCurrentPhoto,
  setPhotoPreview,
  setShowForm
) => {
  setFormMode("edit");
  setEditEmpId(emp.empId);
  setFormData({
    empName: emp.empName,
    empdesignation: emp.empdesignation,
    empphone: emp.empphone,
    empemail: emp.empemail,
    empdepartmentId: emp.empdepartmentId || "",
    empType: emp.empType,
    empisActive: emp.empisActive,
    empprofilePhotoFile: null,
  });
  setCurrentPhoto(emp.empprofilePhoto);
  setPhotoPreview(null);
  setShowForm(true);
};

// Delete employee handler
export const handleDelete = (
  empId,
  changedByEmpId,
  token,
  setConfirmBox,
  setAlert,
  fetchEmployees
) => {
  setConfirmBox({
    title: "Delete Employee",
    message: "Are you sure you want to delete this employee?",
    onConfirm: async () => {
      try {
        const response = await axios.delete(
          // Correct API call for delete employee, using changedByEmpId as a query parameter
          `${baseUrl}employee/${empId}?changedByEmpId=${changedByEmpId}`,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({
          title: "Deleted",
          message: response.data.message || "Employee deleted successfully.",
        });
        fetchEmployees();
      } catch (err) {
        setAlert({
          title: "Error",
          message: err.response?.data?.message || "Failed to delete employee.",
        });
      } finally {
        setConfirmBox(null);
      }
    },
    onCancel: () => setConfirmBox(null),
  });
};