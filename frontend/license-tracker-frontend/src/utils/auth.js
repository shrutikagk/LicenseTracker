// src/utils/auth.js

export const isAuthenticated = () => {
  return !!localStorage.getItem('token')
}

export const getRole = () => {
  return localStorage.getItem('role') // ADMIN / USER / AUDITOR
}

export const getToken = () => {
  return localStorage.getItem('token')
}

export const getUsername = () => {
  return localStorage.getItem('username')
}
export const isAdmin = () => {
  const role = localStorage.getItem('role')  // or decode JWT
  return role === 'ADMIN'
}