import { ref, onUnmounted } from 'vue'

/**
 * Tesseract.js OCR 识别 composable
 * 支持中英文混合识别，用于拍照提取板书/PPT文字
 */
export function useOCR() {
  const worker = ref(null)
  const progress = ref(0)
  const ready = ref(false)
  const loading = ref(false)

  async function init() {
    if (worker.value) return
    loading.value = true
    try {
      const { createWorker } = await import('tesseract.js')
      worker.value = await createWorker('chi_sim+eng', 1, {
        logger: (m) => {
          if (m.status === 'recognizing text') {
            progress.value = Math.round(m.progress * 100)
          }
        }
      })
      ready.value = true
    } catch (e) {
      console.error('OCR worker init failed:', e)
    } finally {
      loading.value = false
    }
  }

  async function recognize(imageFile) {
    if (!worker.value) await init()
    if (!worker.value) throw new Error('OCR worker not available')
    progress.value = 0
    const { data: { text } } = await worker.value.recognize(imageFile)
    progress.value = 100
    return text.trim()
  }

  async function terminate() {
    if (worker.value) {
      try { await worker.value.terminate() } catch {}
      worker.value = null
      ready.value = false
    }
  }

  onUnmounted(() => { terminate() })

  return { init, recognize, terminate, progress, ready, loading }
}