import request from '@/utils/request'

// 获取已上架的问题列表
export function getPublishedList(pageNum = 1, pageSize = 10, title = '') {
  let url = `/question/list/published?pageNum=${pageNum}&pageSize=${pageSize}`
  if (title) {
    url += `&title=${encodeURIComponent(title)}`
  }
  return request({
    url: url,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 获取所有问题列表（管理员专用）
export function getAllQuestionList(pageNum = 1, pageSize = 10, title = '') {
  let url = `/question/list/all?pageNum=${pageNum}&pageSize=${pageSize}`
  if (title) {
    url += `&title=${encodeURIComponent(title)}`
  }
  return request({
    url: url,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 审核问题
export function auditQuestion(id, status) {
  return request({
    url: '/question/audit',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    params: { id, status }
  })
}

// 删除问题
export function deleteQuestion(id) {
  return request({
    url: `/question/delete/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 添加问题
export function addQuestion(data) {
  return request({
    url: '/question/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 更新问题
export function updateQuestion(data) {
  return request({
    url: '/question/update',
    method: 'patch',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 获取我的收藏列表
export function getMyCollectList(pageNum = 1, pageSize = 10) {
  return request({
    url: `/question/collect/list?pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 添加收藏
export function addQuestionCollect(studyQuestionId) {
  return request({
    url: '/question/collect/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data: { studyQuestionId }
  })
}

// 取消收藏
export function removeQuestionCollect(studyQuestionId) {
  return request({
    url: '/question/collect/remove',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data: { studyQuestionId }
  })
}

// 检查是否收藏
export function checkQuestionCollect(studyQuestionId) {
  return request({
    url: '/question/collect/check',
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    params: { studyQuestionId }
  })
}

// 获取问题收藏列表
export function getQuestionCollectList(pageNum = 1, pageSize = 10) {
  return request({
    url: `/question/collect/list?pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 获取评论列表
export function getCommentList(studyQuestionId, pageNum = 1, pageSize = 20) {
  return request({
    url: `/comment/list?studyQuestionId=${studyQuestionId}&pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 添加评论
export function addComment(data) {
  return request({
    url: '/comment/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    data
  })
}

// 删除评论
export function deleteComment(id) {
  return request({
    url: `/comment/delete/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 管理员删除评论
export function adminDeleteComment(id) {
  return request({
    url: `/comment/adminDelete/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 获取所有评论列表（管理员专用）
export function getAllCommentList(pageNum = 1, pageSize = 20) {
  return request({
    url: `/comment/list/all?pageNum=${pageNum}&pageSize=${pageSize}`,
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    }
  })
}

// 管理员获取所有评论列表
export function adminGetAllComments(dto) {
  return request({
    url: '/comment/admin/list',
    method: 'get',
    headers: {
      'Content-Type': 'application/json',
      isToken: true
    },
    params: dto
  })
}

// 获取问题简单列表（用于下拉选择）
export function getSimpleQuestionList() {
  return request({
    url: '/question/list-simple',
    method: 'get',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}
