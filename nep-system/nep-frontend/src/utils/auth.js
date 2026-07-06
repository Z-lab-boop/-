const TOKEN_KEY = 'NEP_TOKEN'
const USER_ID_KEY = 'NEP_USER_ID'
const USER_NAME_KEY = 'NEP_USER_NAME'
const ROLE_KEY = 'NEP_ROLE'

export const ROLES = {
  SUPERVISOR: 'SUPERVISOR',
  GRID: 'GRID',
  ADMIN: 'ADMIN'
}

export function setSession({ token, role, userId, userName }) {
  if (token) localStorage.setItem(TOKEN_KEY, token)
  if (role) localStorage.setItem(ROLE_KEY, role)
  if (userId !== undefined && userId !== null) localStorage.setItem(USER_ID_KEY, String(userId))
  if (userName) localStorage.setItem(USER_NAME_KEY, userName)
}

export function getSession() {
  return {
    token: localStorage.getItem(TOKEN_KEY),
    role: localStorage.getItem(ROLE_KEY),
    userId: localStorage.getItem(USER_ID_KEY),
    userName: localStorage.getItem(USER_NAME_KEY)
  }
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_ID_KEY)
  localStorage.removeItem(USER_NAME_KEY)
  localStorage.removeItem(ROLE_KEY)
}

export function isLoggedIn() {
  return Boolean(localStorage.getItem(TOKEN_KEY))
}

export function hasRole(role) {
  return localStorage.getItem(ROLE_KEY) === role
}
