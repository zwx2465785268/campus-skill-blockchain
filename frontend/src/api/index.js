import request from '../utils/request'

export const login = (data) => request.post('/user/login', data)

export const register = (data) => request.post('/user/register', data)

export const listStudents = () => request.get('/user/students')

export const listTeachers = () => request.get('/user/teachers')

export const assignTeacher = (studentId, teacherId) => request.put('/admin/assign-teacher', null, { params: { studentId, teacherId } })

export const submitSkill = (data) => request.post('/skill/submit', data)

export const verifySkill = (data) => request.post('/skill/verify', data)

export const schoolVerifySkill = (data) => request.post('/skill/school-verify', data)

export const uploadSkillImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/skill/upload-image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const mySkills = () => request.get('/skill/my-skills')

export const pendingSkills = () => request.get('/skill/pending')

export const pendingSkillsPage = (page = 1, size = 10) => request.get('/skill/pending/page', { params: { page, size } })

export const pendingSchoolSkills = () => request.get('/skill/school-pending')

export const pendingSchoolSkillsPage = (page = 1, size = 10) => request.get('/skill/school-pending/page', { params: { page, size } })

export const approvedSkillsPage = (page = 1, size = 10) => request.get('/skill/approved/page', { params: { page, size } })

export const allSkillsPage = (page = 1, size = 10) => request.get('/skill/all/page', { params: { page, size } })

export const studentSkills = (userId) => request.get(`/skill/student/${userId}`)

export const studentSkillsPage = (userId, page = 1, size = 10) => request.get(`/skill/student/${userId}/page`, { params: { page, size } })

export const addJob = (data) => request.post('/job/add', data)

export const evaluateJob = (data) => request.post('/job/evaluate', data)

export const myJobs = () => request.get('/job/my-jobs')

export const companyJobs = () => request.get('/job/company-jobs')

export const companyJobsPage = (page = 1, size = 10) => request.get('/job/company-jobs/page', { params: { page, size } })

export const studentJobs = (userId) => request.get(`/job/student/${userId}`)

export const myCredit = () => request.get('/credit/my')

export const myCreditDetail = () => request.get('/credit/my-detail')

export const queryCredit = (userId) => request.get(`/credit/${userId}`)

export const listUsers = () => request.get('/admin/users')

export const listUsersPage = (page = 1, size = 10) => request.get('/admin/users/page', { params: { page, size } })

export const deleteUser = (userId) => request.delete(`/admin/user/${userId}`)
export const adminStats = () => request.get('/admin/stats')
export const searchSkills = (keyword) => request.get('/skill/search', { params: { keyword } })
export const skillHistory = (skillId) => request.get(`/skill/history/${skillId}`)
