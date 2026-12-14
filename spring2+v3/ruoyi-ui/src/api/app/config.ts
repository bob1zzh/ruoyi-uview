import request from '@/utils/request'

// 系统配置管理

export function listConfig(query: any) {
  return request({
    url: '/api/config/list',
    method: 'post',
    data: query,
    repeatSubmit: false
  })
}

export function getConfig(id: string | number) {
  return request({
    url: '/api/config/configInfo',
    method: 'post',
    data: { id },
    repeatSubmit: false
  })
}

export function addConfig(data: any) {
  return request({
    url: '/api/config/add',
    method: 'post',
    data: data
  })
}

export function updateConfig(data: any) {
  return request({
    url: '/api/config/edit',
    method: 'post',
    data: data
  })
}

export function delConfig(ids: string | number | (string | number)[]) {
  return request({
    url: '/api/config/remove',
    method: 'post',
    data: Array.isArray(ids) ? ids : [ids]
  })
}

/** 查询小程序预设头像（登录 Logo） */
export function getMiniAvatarConfig() {
  return request({
    url: '/api/config/miniAvatarInfo',
    method: 'post',
    repeatSubmit: false
  })
}

/** 保存小程序预设头像 */
export function updateMiniAvatarConfig(data: { avatar: string }) {
  return request({
    url: '/api/config/miniAvatarEdit',
    method: 'post',
    data
  })
}

export function getDistributionRewardConfig() {
  return request({
    url: '/api/config/distributionRewardInfo',
    method: 'post'
  })
}

export function updateDistributionRewardConfig(data: any) {
  return request({
    url: '/api/config/distributionRewardEdit',
    method: 'post',
    data
  })
}
