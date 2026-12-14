import request from '@/utils/request'

// 轮播图管理

export function listBanner(query: any) {
  return request({
    url: '/api/banner/list',
    method: 'post',
    data: query,
    repeatSubmit: false
  })
}

export function getBanner(id: string | number) {
  return request({
    url: '/api/banner/info',
    method: 'post',
    data: { id },
    repeatSubmit: false
  })
}

export function addBanner(data: any) {
  return request({
    url: '/api/banner/add',
    method: 'post',
    data: data
  })
}

export function updateBanner(data: any) {
  return request({
    url: '/api/banner/edit',
    method: 'post',
    data: data
  })
}

export function delBanner(ids: (string | number)[]) {
  return request({
    url: '/api/banner/remove',
    method: 'post',
    data: ids
  })
}

export function changeBannerStatus(id: string | number, status: string | number) {
  return request({
    url: '/api/banner/edit',
    method: 'post',
    data: { id, status }
  })
}
