import request from '../request.js'

/**
 * 上传本地文件到服务器（multipart/form-data，字段名 file）
 * 自动携带登录令牌；返回 { url, fileName, size, contentType, isImage }
 * @param {File} file 通过文件选择框拿到的 File 对象
 * @param {(percent:number)=>void} onProgress 可选上传进度回调
 */
export function uploadFile(file, onProgress) {
  const fd = new FormData()
  fd.append('file', file)
  return request({
    url: '/upload',
    method: 'post',
    data: fd,
    timeout: 60000,
    onUploadProgress: e => {
      if (onProgress && e.total) onProgress(Math.round((e.loaded * 100) / e.total))
    }
  })
}

/** 供 <img src> / <a href> 使用的完整访问地址（/api 已由 Vite 代理到 8080） */
export function fileUrl(url) {
  if (!url) return ''
  if (/^(https?:|data:|blob:)/i.test(url)) return url
  return url.startsWith('/') ? url : '/' + url
}
