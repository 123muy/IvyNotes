import request from './request'

/**
 * 数据导出 API
 */
export const exportApi = {
  /**
   * 导出笔记数据为 Excel
   * 返回 Blob 流，前端触发浏览器下载
   */
  exportNotes: async () => {
    const response = await fetch('/api/export/notes', {
      headers: {
        Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
      }
    })
    if (!response.ok) throw new Error('导出失败')
    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '笔记数据导出.xlsx'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  }
}