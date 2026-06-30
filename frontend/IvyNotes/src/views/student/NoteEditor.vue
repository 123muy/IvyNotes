<template>
  <div class="editor-page">
    <div class="top-bar">
      <button class="btn-cancel" @click="$router.back()">取消</button>
      <span class="tag-badge">📝 {{ activeTag }}</span>
      <button class="btn-publish" :disabled="publishing" @click="publish">{{ publishing ? '发布中...' : '发布' }}</button>
    </div>
    <div class="editor-area">
      <input v-model="title" class="title-input" placeholder="输入标题..." />
      <div class="tag-row">
        <button v-for="t in tags" :key="t" :class="{ active: activeTag === t }" @click="activeTag = t">{{ t }}</button>
      </div>
      <div ref="editorRef" class="quill-editor"></div>
      <div class="ocr-section">
        <input ref="fileInput" type="file" accept="image/*" @change="handleOCR" style="display:none" />
        <el-button size="small" @click="triggerOCR" class="ocr-btn">📷 OCR 拍照识别</el-button>
        <span v-if="ocrLoading" class="ocr-status">识别中...</span>
      </div>
    </div>
    <div class="toolbar">
      <label class="tool-item">
        <svg viewBox="0 0 24 24">
          <path
            d="M12 12m-3.2 0a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0-6.4 0M9 2L7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2h-3.17L15 2H9z" />
        </svg>
        <span>图片</span>
        <input type="file" accept="image/*" @change="handleImageUpload" style="display:none" ref="imgInput" />
      </label>
      <div class="tool-item" @click="preview">
        <svg viewBox="0 0 24 24">
          <path
            d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" />
        </svg>
        <span>预览</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { noteApi } from '@/api/note'
import { uploadApi } from '@/api/upload'

const router = useRouter()
const route = useRoute()
const title = ref('')
const activeTag = ref('复习大纲')
const ocrLoading = ref(false)
const publishing = ref(false)
const editorRef = ref()
const fileInput = ref()
const imgInput = ref()
let quill = null

const tags = ['复习大纲', '考试重点', '学习技巧', '知识拓展', '灵感随笔', '错题本']

const editId = ref(null)

function triggerOCR() { fileInput.value?.click() }

onMounted(async () => {
  const Q = (await import('quill')).default
  await import('quill/dist/quill.snow.css')
  quill = new Q(editorRef.value, {
    theme: 'snow',
    placeholder: '在这里编写内容...',
    modules: { toolbar: [['bold', 'italic', 'underline'], [{ list: 'ordered' }, { list: 'bullet' }], ['blockquote', 'code-block'], [{ header: [1, 2, 3, false] }], ['link', 'image'], ['clean']] }
  })
  // 如果是编辑模式，加载已有笔记
  const id = route.query.id
  if (id) {
    editId.value = Number(id)
    try {
      const note = await noteApi.detail(editId.value)
      title.value = note.title || ''
      if (note.tags) {
        const tagList = typeof note.tags === 'string' ? JSON.parse(note.tags) : note.tags
        if (tagList.length > 0) activeTag.value = tagList[0]
      }
      if (note.content && quill) {
        quill.root.innerHTML = note.content
      }
    } catch { /* 加载失败 */ }
  }
})

onUnmounted(() => { quill = null })

function preview() {
  const c = quill?.root?.innerHTML || ''
  ElMessageBox.alert(c || '暂无内容', '预览', { dangerouslyUseHTMLString: true, confirmButtonText: '关闭' })
}

async function publish() {
  if (!title.value.trim()) { ElMessage.warning('请输入标题'); return }
  const content = quill?.root?.innerHTML || ''
  if (!content.trim() || content === '<p><br></p>') { ElMessage.warning('请输入内容'); return }
  publishing.value = true
  try {
    const data = {
      title: title.value.trim(),
      content,
      tags: JSON.stringify([activeTag.value]),
      subject: 'other',
      type: 'STUDENT'
    }
    if (editId.value) {
      await noteApi.update(editId.value, data)
      ElMessage.success('笔记已更新')
    } else {
      await noteApi.create(data)
      ElMessage.success('发布成功！')
    }
    router.push('/plaza')
  } catch { /* 错误已在拦截器处理 */ }
  finally { publishing.value = false }
}

async function handleImageUpload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  try {
    const res = await uploadApi.image(file)
    const url = res?.url || res
    if (url && quill) {
      const range = quill.getSelection()?.index ?? quill.getLength()
      quill.insertEmbed(range || 0, 'image', url)
      ElMessage.success('图片上传成功')
    }
  } catch { /* 上传失败 */ }
  e.target.value = ''
}

async function handleOCR(e) {
  const file = e.target.files?.[0]
  if (!file) return
  ocrLoading.value = true
  try {
    const Tesseract = await import('tesseract.js')
    const worker = await Tesseract.createWorker('chi_sim+eng')
    const { data: { text } } = await worker.recognize(file)
    if (text.trim()) {
      const idx = quill?.getSelection()?.index ?? quill?.getLength()
      quill?.insertText(idx || 0, text.trim())
      ElMessage.success('OCR 识别完成')
    } else { ElMessage.warning('未识别到文字') }
    await worker.terminate()
  } catch { ElMessage.error('OCR 识别失败') }
  finally { ocrLoading.value = false; e.target.value = '' }
}
</script>

<style scoped>
.editor-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg)
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: rgba(255, 255, 255, .95);
  backdrop-filter: blur(10px);
  z-index: 10;
  border-bottom: 1px solid rgba(0, 0, 0, .04)
}

.btn-cancel {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--sub);
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 16px;
  transition: all .15s
}

.btn-cancel:hover {
  color: var(--text);
  background: rgba(0, 0, 0, .03)
}

.tag-badge {
  font-size: 11px;
  color: var(--accent-deep);
  background: rgba(240, 160, 80, .12);
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600
}

.btn-publish {
  background: linear-gradient(135deg, var(--primary), #3CC49C);
  color: #fff;
  padding: 8px 20px;
  border-radius: 20px;
  font-weight: 600;
  border: none;
  font-size: 14px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(82, 196, 160, .3);
  transition: all .15s
}

.btn-publish:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(82, 196, 160, .4)
}

.btn-publish:disabled {
  opacity: .6;
  cursor: not-allowed
}

.editor-area {
  flex: 1;
  padding: 16px;
  overflow-y: auto
}

.title-input {
  width: 100%;
  border: none;
  outline: none;
  font-size: 20px;
  font-weight: 700;
  background: transparent;
  margin-bottom: 14px;
  color: var(--text)
}

.title-input::placeholder {
  color: #ccc
}

.tag-row {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
  flex-wrap: wrap
}

.tag-row button {
  font-size: 12px;
  padding: 6px 14px;
  border-radius: 16px;
  border: 1.5px solid rgba(0, 0, 0, .1);
  color: var(--sub);
  cursor: pointer;
  background: var(--card);
  transition: all .15s
}

.tag-row button.active {
  border-color: var(--primary);
  background: rgba(58, 143, 143, .08);
  color: var(--primary);
  font-weight: 600
}

.quill-editor {
  min-height: 280px
}

:deep(.ql-toolbar) {
  border-radius: 10px 10px 0 0;
  border-color: rgba(0, 0, 0, .06)
}

:deep(.ql-container) {
  border-radius: 0 0 10px 10px;
  border-color: rgba(0, 0, 0, .06);
  min-height: 250px;
  font-size: 15px
}

.ocr-section {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 10px
}

.ocr-btn {
  border-radius: 10px;
  font-size: 12px;
  border: 1.5px dashed rgba(0, 0, 0, .15);
  color: var(--sub);
  background: transparent
}

.ocr-btn:hover {
  border-color: var(--primary);
  color: var(--primary)
}

.ocr-status {
  font-size: 11px;
  color: var(--primary)
}

.toolbar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 56px;
  background: var(--card);
  border-top: 1px solid rgba(0, 0, 0, .04);
  padding-bottom: env(safe-area-inset-bottom)
}

.tool-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: var(--sub);
  cursor: pointer;
  transition: all .15s
}

.tool-item:hover {
  color: var(--primary)
}

.tool-item svg {
  width: 22px;
  height: 22px;
  fill: currentColor
}
</style>