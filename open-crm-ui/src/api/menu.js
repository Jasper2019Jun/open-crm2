import request from '@/utils/request'

export function getMenuList() {
  return request({
    url: '/api/menu/list',
    method: 'get'
  })
}

export function getMenuTree() {
  return request({
    url: '/api/menu/tree',
    method: 'get'
  })
}

export function saveMenu(data) {
  return request({
    url: '/api/menu/save',
    method: 'post',
    data
  })
}

export function updateMenu(data) {
  return request({
    url: '/api/menu/update',
    method: 'put',
    data
  })
}

export function deleteMenu(id) {
  return request({
    url: `/api/menu/delete/${id}`,
    method: 'delete'
  })
}

export function getMenuInfo(id) {
  return request({
    url: `/api/menu/info/${id}`,
    method: 'get'
  })
}
