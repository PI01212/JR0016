import request from '@/utils/request'

// 创建学习记录
export function createLog(data) {
  return request({
    url: '/study-log/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}

// 获取学习记录列表
export function getLogList(pageNum = 1, pageSize = 10, materialId = null) {
  let url = `/study-log/list?pageNum=${pageNum}&pageSize=${pageSize}`
  if (materialId) {
    url += `&materialId=${materialId}`
  }
  return request({
    url: url,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 获取学习记录详情
export function getLogDetail(id) {
  return request({
    url: `/study-log/${id}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 更新学习记录
export function updateLog(data) {
  return request({
    url: '/study-log/update',
    method: 'put',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}

// 删除学习记录
export function deleteLog(id) {
  return request({
    url: `/study-log/delete/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}