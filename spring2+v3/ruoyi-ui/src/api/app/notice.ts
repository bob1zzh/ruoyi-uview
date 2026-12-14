import request from '@/utils/request'

// 通知管理

export function listNotice(query: any) {
  return request({
    url: '/api/notice/list',
    method: 'post',
    data: query,
    repeatSubmit: false
  })
}

export function getNotice(id: string | number) {
  return request({
    url: '/api/notice/info',
    method: 'post',
    data: { id },
    repeatSubmit: false
  })
}

export function addNotice(data: any) {
  return request({
    url: '/api/notice/add',
    method: 'post',
    data: data
  })
}

export function updateNotice(data: any) {
  return request({
    url: '/api/notice/edit',
    method: 'post',
    data: data
  })
}

export function delNotice(ids: (string | number)[]) {
  return request({
    url: '/api/notice/remove',
    method: 'post',
    data: ids
  })
}

export function changeNoticeStatus(id: string | number, status: string | number) {
  return request({
    url: '/api/notice/edit',
    method: 'post',
    data: { id, status }
  })
}
