import { adminHttp } from './request'

// ---------- 登录 / 员工 ----------
export const adminLogin = (data) => adminHttp.post('/admin/employee/login', data)
export const adminLogout = () => adminHttp.post('/admin/employee/logout')
export const getEmployees = (params) => adminHttp.get('/admin/employee/page', { params })
export const getEmployee = (id) => adminHttp.get(`/admin/employee/${id}`)
export const addEmployee = (data) => adminHttp.post('/admin/employee', data)
export const updateEmployee = (data) => adminHttp.put('/admin/employee', data)
export const setEmployeeStatus = (status, id) => adminHttp.post(`/admin/employee/status/${status}`, null, { params: { id } })

// ---------- 分类 ----------
export const getCategoryPage = (params) => adminHttp.get('/admin/category/page', { params })
export const getCategoryList = (type) => adminHttp.get('/admin/category/list', { params: { type } })
export const addCategory = (data) => adminHttp.post('/admin/category', data)
export const updateCategory = (data) => adminHttp.put('/admin/category', data)
export const deleteCategory = (id) => adminHttp.delete('/admin/category', { params: { id } })
export const setCategoryStatus = (status, id) => adminHttp.post(`/admin/category/status/${status}`, null, { params: { id } })

// ---------- 商品（dish） ----------
export const getDishPage = (params) => adminHttp.get('/admin/dish/page', { params })
export const getAdminDish = (id) => adminHttp.get(`/admin/dish/${id}`)
export const addDish = (data) => adminHttp.post('/admin/dish', data)
export const updateDish = (data) => adminHttp.put('/admin/dish', data)
export const deleteDish = (ids) => adminHttp.delete('/admin/dish', { params: { ids: Array.isArray(ids) ? ids.join(',') : ids } })
export const setDishStatus = (status, id) => adminHttp.post(`/admin/dish/status/${status}`, null, { params: { id } })
export const getDishList = (categoryId) => adminHttp.get('/admin/dish/list', { params: { categoryId } })

// ---------- 护理套餐（setmeal） ----------
export const getSetmealPage = (params) => adminHttp.get('/admin/setmeal/page', { params })
export const getAdminSetmeal = (id) => adminHttp.get(`/admin/setmeal/${id}`)
export const addSetmeal = (data) => adminHttp.post('/admin/setmeal', data)
export const updateSetmeal = (data) => adminHttp.put('/admin/setmeal', data)
export const deleteSetmeal = (ids) => adminHttp.delete('/admin/setmeal', { params: { ids: Array.isArray(ids) ? ids.join(',') : ids } })
export const setSetmealStatus = (status, id) => adminHttp.post(`/admin/setmeal/status/${status}`, null, { params: { id } })

// ---------- 订单 ----------
export const searchOrders = (params) => adminHttp.get('/admin/order/conditionSearch', { params })
export const getOrderStatistics = () => adminHttp.get('/admin/order/statistics')
export const getAdminOrderDetail = (id) => adminHttp.get(`/admin/order/details/${id}`)
export const confirmOrder = (id) => adminHttp.put('/admin/order/confirm', { id, status: 3 })
export const rejectOrder = (data) => adminHttp.put('/admin/order/rejection', data)
export const cancelOrderByAdmin = (data) => adminHttp.put('/admin/order/cancel', data)
export const deliverOrder = (id) => adminHttp.put(`/admin/order/delivery/${id}`)
export const completeOrder = (id) => adminHttp.put(`/admin/order/complete/${id}`)

// ---------- 用户 ----------
export const getUserPage = (params) => adminHttp.get('/admin/user/page', { params })
export const setUserStatus = (status, id) => adminHttp.post(`/admin/user/status/${status}`, null, { params: { id } })

// ---------- 店铺 ----------
export const getAdminShopStatus = () => adminHttp.get('/admin/shop/status')
export const setAdminShopStatus = (status) => adminHttp.put(`/admin/shop/${status}`)

// 上传地址（配合 el-upload 使用）
export const UPLOAD_URL = '/api/admin/common/upload'
