
import api from "./api";

// Get authentication token
const getAuthHeaders = () => {
  const token =
    localStorage.getItem("authToken") ||
    sessionStorage.getItem("authToken");

  if (!token) {
    throw new Error("Authentication token not found. Please login again.");
  }

  return {
    Authorization: `Bearer ${token}`,
  };
};

// ---------------- TIMETABLE APIs ----------------

export const getClassSessions = () => {
  return api.get("/api/class-sessions", {
    headers: getAuthHeaders(),
  });
};

export const getTeacherLectures = (date) => {
  return api.get("/api/teacher/daily-schedule/lectures", {
    params: { date },
    headers: getAuthHeaders(),
  });
};

export const getPracticalSessions = () => {
  return api.get("/api/practical-sessions", {
    headers: getAuthHeaders(),
  });
};

export const releaseClassSession = (sessionId) => {
  return api.put(
    `/api/class-sessions/${sessionId}/release`,
    null,
    { headers: getAuthHeaders() }
  );
};

export const releasePracticalSession = (sessionId) => {
  return api.put(
    `/api/practical-sessions/${sessionId}/release`,
    null,
    { headers: getAuthHeaders() }
  );
};

export const getBookings = () => {
  return api.get("/api/bookings", {
    headers: getAuthHeaders(),
  });
};

export const createBooking = (booking) => {
  return api.post("/api/bookings", booking, {
    headers: getAuthHeaders(),
  });
};

export const releaseBooking = (bookingId) => {
  return api.put(
    `/api/bookings/${bookingId}/release`,
    null,
    { headers: getAuthHeaders() }
  );
};

export const getRoomAvailability = (query) => {
  return api.get("/api/availability", {
    params: query,
    headers: getAuthHeaders(),
  });
};

// ---------------- STAFF APIs ----------------

// Get all staff
export const getAllStaff = () => {
  return api.get("/api/staff", {
    headers: getAuthHeaders(),
  });
};

// Update staff information
export const updateStaff = (staffId, staffData) => {
  return api.put(`/api/staff/${staffId}`, staffData, {
    headers: getAuthHeaders(),
  });
};

// Change staff status
export const updateStaffStatus = (staffId, status) => {
  return api.put(
    `/api/staff/${staffId}/status`,
    null,
    {
      params: { status },
      headers: getAuthHeaders(),
    }
  );
};

// Delete staff
export const deleteStaff = (staffId) => {
  return api.delete(`/api/staff/${staffId}`, {
    headers: getAuthHeaders(),
  });
};

// ---------------- COURSE APIs ----------------

export const getAllDepartments = () => {
  return api.get("/api/departments", {
    headers: getAuthHeaders(),
  });
};

export const getAllPrograms = () => {
  return api.get("/api/programs", {
    headers: getAuthHeaders(),
  });
};

export const createProgram = (program) => {
  return api.post("/api/programs", program, {
    headers: getAuthHeaders(),
  });
};

export const updateProgram = (programId, program) => {
  return api.put(`/api/programs/${programId}`, program, {
    headers: getAuthHeaders(),
  });
};

export const deleteProgram = (programId) => {
  return api.delete(`/api/programs/${programId}`, {
    headers: getAuthHeaders(),
  });
};

// Get all courses
export const getAllCourses = () => {
  return api.get("/api/courses", {
    headers: getAuthHeaders(),
  });
};

// Get course by ID
export const getCourseById = (courseId) => {
  return api.get(`/api/courses/${courseId}`, {
    headers: getAuthHeaders(),
  });
};

// Add new course
export const createCourse = (courseData) => {
  return api.post("/api/courses", courseData, {
    headers: getAuthHeaders(),
  });
};

// Update course
export const updateCourse = (courseId, courseData) => {
  return api.put(`/api/courses/${courseId}`, courseData, {
    headers: getAuthHeaders(),
  });
};

// Delete course
export const deleteCourse = (courseId) => {
  return api.delete(`/api/courses/${courseId}`, {
    headers: getAuthHeaders(),
  });
};


// ---------------- CLASSROOM APIs ----------------

// Get all classrooms
export const getAllClassrooms = () => {
  return api.get("/api/classrooms", {
    headers: getAuthHeaders(),
  });
};

export const getAllPracticalLabs = () => {
  return api.get("/api/practical-labs", {
    headers: getAuthHeaders(),
  });
};

export const getAllProgramYears = () => {
  return api.get("/api/program-years", {
    headers: getAuthHeaders(),
  });
};

export const createProgramYear = (programYear) => {
  return api.post("/api/program-years", programYear, {
    headers: getAuthHeaders(),
  });
};

export const updateProgramYear = (programYearId, programYear) => {
  return api.put(`/api/program-years/${programYearId}`, programYear, {
    headers: getAuthHeaders(),
  });
};

export const deleteProgramYear = (programYearId) => {
  return api.delete(`/api/program-years/${programYearId}`, {
    headers: getAuthHeaders(),
  });
};

export const getAllSemesters = () => {
  return api.get("/api/semesters", {
    headers: getAuthHeaders(),
  });
};

export const createSemester = (semester) => {
  return api.post("/api/semesters", semester, {
    headers: getAuthHeaders(),
  });
};

export const updateSemester = (semesterId, semester) => {
  return api.put(`/api/semesters/${semesterId}`, semester, {
    headers: getAuthHeaders(),
  });
};

export const deleteSemester = (semesterId) => {
  return api.delete(`/api/semesters/${semesterId}`, {
    headers: getAuthHeaders(),
  });
};

export const getAllTeachingAssignments = () => {
  return api.get("/api/teaching-assignments", {
    headers: getAuthHeaders(),
  });
};

export const createTeachingAssignment = (assignment) => {
  return api.post("/api/teaching-assignments", assignment, {
    headers: getAuthHeaders(),
  });
};

export const updateTeachingAssignment = (assignmentId, assignment) => {
  return api.put(`/api/teaching-assignments/${assignmentId}`, assignment, {
    headers: getAuthHeaders(),
  });
};

export const deleteTeachingAssignment = (assignmentId) => {
  return api.delete(`/api/teaching-assignments/${assignmentId}`, {
    headers: getAuthHeaders(),
  });
};

export const getAllPracticalAssignments = () => {
  return api.get("/api/practical-assignments", {
    headers: getAuthHeaders(),
  });
};

export const createPracticalAssignment = (assignment) => {
  return api.post("/api/practical-assignments", assignment, {
    headers: getAuthHeaders(),
  });
};

export const updatePracticalAssignment = (assignmentId, assignment) => {
  return api.put(`/api/practical-assignments/${assignmentId}`, assignment, {
    headers: getAuthHeaders(),
  });
};

export const deletePracticalAssignment = (assignmentId) => {
  return api.delete(`/api/practical-assignments/${assignmentId}`, {
    headers: getAuthHeaders(),
  });
};

export const getAllWeeklySchedules = () => {
  return api.get("/api/weekly-schedules", {
    headers: getAuthHeaders(),
  });
};

export const createWeeklySchedule = (schedule) => {
  return api.post("/api/weekly-schedules", schedule, {
    headers: getAuthHeaders(),
  });
};

export const updateWeeklySchedule = (scheduleId, schedule) => {
  return api.put(`/api/weekly-schedules/${scheduleId}`, schedule, {
    headers: getAuthHeaders(),
  });
};

export const deleteWeeklySchedule = (scheduleId) => {
  return api.delete(`/api/weekly-schedules/${scheduleId}`, {
    headers: getAuthHeaders(),
  });
};

export const generateClassSessions = (scheduleId) => {
  return api.post(`/api/weekly-schedules/${scheduleId}/generate-sessions`, null, {
    headers: getAuthHeaders(),
  });
};

export const getAllPracticalSchedules = () => {
  return api.get("/api/practical-schedules", {
    headers: getAuthHeaders(),
  });
};

export const createPracticalSchedule = (schedule) => {
  return api.post("/api/practical-schedules", schedule, {
    headers: getAuthHeaders(),
  });
};

export const updatePracticalSchedule = (scheduleId, schedule) => {
  return api.put(`/api/practical-schedules/${scheduleId}`, schedule, {
    headers: getAuthHeaders(),
  });
};

export const deletePracticalSchedule = (scheduleId) => {
  return api.delete(`/api/practical-schedules/${scheduleId}`, {
    headers: getAuthHeaders(),
  });
};

export const generatePracticalSessions = (scheduleId) => {
  return api.post(
    `/api/practical-schedules/${scheduleId}/generate-sessions`,
    null,
    { headers: getAuthHeaders() }
  );
};

// Add classroom
export const createClassroom = (classroomData) => {
  return api.post("/api/classrooms", classroomData, {
    headers: getAuthHeaders(),
  });
};

// Update classroom
export const updateClassroom = (classroomId, classroomData) => {
  return api.put(
    `/api/classrooms/${classroomId}`,
    classroomData,
    {
      headers: getAuthHeaders(),
    }
  );
};

// Delete classroom
export const deleteClassroom = (classroomId) => {
  return api.delete(`/api/classrooms/${classroomId}`, {
    headers: getAuthHeaders(),
  });
};


 // ---------------- ACADEMIC YEAR APIs ----------------

// Get all academic years
export const getAllAcademicYears = () => {
  return api.get("/api/academic-years", {
    headers: getAuthHeaders(),
  });
};

// Get academic year by ID
export const getAcademicYearById = (academicYearId) => {
  return api.get(`/api/academic-years/${academicYearId}`, {
    headers: getAuthHeaders(),
  });
};

// Add academic year
export const createAcademicYear = (academicYearData) => {
  return api.post("/api/academic-years", academicYearData, {
    headers: getAuthHeaders(),
  });
};

// Update academic year
export const updateAcademicYear = (academicYearId, academicYearData) => {
  return api.put(
    `/api/academic-years/${academicYearId}`,
    academicYearData,
    {
      headers: getAuthHeaders(),
    }
  );
};

// Delete academic year
export const deleteAcademicYear = (academicYearId) => {
  return api.delete(`/api/academic-years/${academicYearId}`, {
    headers: getAuthHeaders(),
  });
};

