import request from '@/utils/request'

// 添加资料到计划
export function addToPlan(data) {
  return request({
    url: '/plan/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}

// 获取我的计划列表
export function getMyPlanList(pageNum = 1, pageSize = 10) {
  return request({
    url: `/plan/list?pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 更新进度
export function updateProgress(data) {
  return request({
    url: '/plan/progress',
    method: 'put',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}

// 移除计划
export function removeFromPlan(id) {
  return request({
    url: `/plan/remove/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 检查是否在计划中
export function checkInPlan(studyMaterialsId) {
  return request({
    url: `/plan/check?studyMaterialsId=${studyMaterialsId}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}