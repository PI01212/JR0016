import request from '@/utils/request'

// 单文件上传
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/common/file/upload',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data',
      isToken: true
    },
    data: formData
  })
}

// 多文件上传
export function uploadFiles(files) {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  
  return request({
    url: '/common/file/uploadBatch',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data',
      isToken: true
    },
    data: formData
  })
}
