import request from '@/utils/request'

export function getRolePage(params) {
  return request({
    url: '/api/role/page',
    method: 'get',
    params
  })
}

export function getRoleList() {
  return request({
    url: '/api/role/list',
    method: 'get'
  })
}

export function getRoleInfo(id) {
  return request({
    url: `/api/role/info/${id}`,
    method: 'get'
  })
}

export function saveRole(data) {
  return request({
    url: '/api/role/save',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/api/role/update',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/api/role/delete/${id}`,
    method: 'delete'
  })
}

export function getRoleMenuIds(roleId) {
  return request({
    url: `/api/role/menu/${roleId}`,
    method: 'get'
  })
}

export function updateRoleMenus(data) {
  return request({
    url: '/api/role/menu',
    method: 'post',
    data
  })
}
