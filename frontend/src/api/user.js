import { userHttp } from './request'

// ---------- 用户 ----------
export const login = (data) => userHttp.post('/user/user/login', data)
export const getUserInfo = () => userHttp.get('/user/user/info')
export const updateUserInfo = (data) => userHttp.put('/user/user/info', data)

// ---------- 店铺 ----------
export const getShopStatus = () => userHttp.get('/user/shop/status')

// ---------- 分类 / 商品 / 护理套餐 ----------
export const getCategories = (type) => userHttp.get('/user/category/list', { params: type ? { type } : {} })
export const getDishes = (categoryId) => userHttp.get('/user/dish/list', { params: categoryId ? { categoryId } : {} })
export const getDish = (id) => userHttp.get(`/user/dish/${id}`)
export const getSetmeals = (categoryId) => userHttp.get('/user/setmeal/list', { params: categoryId ? { categoryId } : {} })
export const getSetmeal = (id) => userHttp.get(`/user/setmeal/${id}`)
export const getSetmealItems = (id) => userHttp.get(`/user/setmeal/dish/${id}`)

// ---------- 购物车 ----------
export const getCart = () => userHttp.get('/user/shoppingCart/list')
export const addCart = (data) => userHttp.post('/user/shoppingCart/add', data)
export const subCart = (data) => userHttp.post('/user/shoppingCart/sub', data)
export const deleteCartItem = (id) => userHttp.delete('/user/shoppingCart/delete', { params: { id } })
export const cleanCart = () => userHttp.delete('/user/shoppingCart/clean')

// ---------- 订单 ----------
export const submitOrder = (data) => userHttp.post('/user/order/submit', data)
export const payOrder = (data) => userHttp.put('/user/order/payment', data)
export const getOrders = (params) => userHttp.get('/user/order/historyOrders', { params })
export const getOrderDetail = (id) => userHttp.get(`/user/order/orderDetail/${id}`)
export const cancelOrder = (id) => userHttp.put(`/user/order/cancel/${id}`)
export const repetitionOrder = (id) => userHttp.post(`/user/order/repetition/${id}`)

// ---------- 地址簿 ----------
export const getAddresses = () => userHttp.get('/user/addressBook/list')
export const getAddress = (id) => userHttp.get(`/user/addressBook/${id}`)
export const addAddress = (data) => userHttp.post('/user/addressBook', data)
export const updateAddress = (data) => userHttp.put('/user/addressBook', data)
export const setDefaultAddress = (data) => userHttp.put('/user/addressBook/default', data)
export const deleteAddress = (id) => userHttp.delete('/user/addressBook', { params: { id } })
export const getDefaultAddress = () => userHttp.get('/user/addressBook/default')
