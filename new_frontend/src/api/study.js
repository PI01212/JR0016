import request from '@/utils/request'

// 获取学习资料列表
export function getMaterialList(data) {
  return request({
    url: '/study/list',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 获取学习资料详情
export function getMaterialDetail(id) {
  return request({
    url: `/study/detail/${id}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 添加学习资料
export function addMaterial(data) {
  return request({
    url: '/study/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 更新学习资料
export function updateMaterial(data) {
  return request({
    url: '/study/update',
    method: 'patch',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 删除学习资料
export function deleteMaterial(id) {
  return request({
    url: `/study/delete/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 获取学习资料简单列表（用于下拉选择）
export function getSimpleMaterialList() {
  return request({
    url: '/study/list-simple',
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 收藏学习资料
export function addCollect(studyMaterialsId) {
  return request({
    url: '/collect/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data: { studyMaterialsId }
  })
}

// 取消收藏学习资料
export function removeCollect(studyMaterialsId) {
  return request({
    url: '/collect/remove',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data: { studyMaterialsId }
  })
}

// 检查是否收藏
export function checkCollectStatus(studyMaterialsId) {
  return request({
    url: '/collect/check',
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    params: { studyMaterialsId }
  })
}

// 获取学习资料收藏列表
export function getMaterialCollectList(pageNum = 1, pageSize = 10) {
  return request({
    url: `/collect/list?pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}