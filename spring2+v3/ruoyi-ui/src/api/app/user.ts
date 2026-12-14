import request from '@/utils/request'

// 用户管理

export function listUser(query: any) {
  return request({
    url: '/api/user/list',
    method: 'post',
    data: query,
    repeatSubmit: false
  })
}

export function getUser(id: string | number) {
  return request({
    url: '/api/user/info',
    method: 'post',
    data: { id },
    repeatSubmit: false
  })
}

export function addUser(data: any) {
  return request({
    url: '/api/user/add',
    method: 'post',
    data: data
  })
}

export function updateUser(data: any) {
  return request({
    url: '/api/user/edit',
    method: 'post',
    data: data
  })
}

export function delUser(ids: (string | number)[]) {
  return request({
    url: '/api/user/remove',
    method: 'post',
    data: ids
  })
}
