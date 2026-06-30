<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">&larr;</button><span class="title">笔记详情</span>
    </div>

    <div v-if="note" class="content-card">
      <h2>{{ note.title }}</h2>
      <div class="meta">
        <span class="author-av" :style="{ background: avColor(note.authorName) }">{{ note.authorName?.charAt(0)
          }}</span>
        <span>{{ note.authorName }}</span><span>&middot;</span><span>{{ fmtTime(note.createTime) }}</span>
        <span class="tag g">{{ note.type === 'TEACHER' ? '老师干货' : '学习笔记' }}</span>
        <span>&#11088; {{ note.starCount }}</span>
      </div>
      <div class="body" v-html="note.content"></div>
    </div>
    <div v-else class="content-card">
      <p>加载中...</p>
    </div>

    <div class="comment-section">
      <div class="sh"><span>&#128172; 评论</span><span class="count">{{ totalComments }}</span></div>

      <template v-for="c in flatComments" :key="c.id">
        <div class="cm" :class="{ 'cm-child': c.parentId }">
          <div class="cm-top" @click="toggleReplyInput(c.id)">
            <div class="cm-av" :style="{ background: avColor(c.userName) }"
              @click.stop="$router.push('/user/' + c.userId)">{{ c.userName?.charAt(0) }}</div>
            <div class="cm-body">
              <span class="cm-name" @click.stop="$router.push('/user/' + c.userId)">{{ c.userName }}</span>
              <span v-if="c.userId === note?.userId" class="cm-badge">作者</span>
              <div class="cm-text">
                <span v-if="c.replyToUserName" class="reply-to">@{{ c.replyToUserName }} </span>{{ c.content }}
              </div>
              <span class="cm-time">{{ fmtTime(c.createTime) }}</span>
              <span class="cm-reply" @click.stop="toggleReplyInput(c.id)">回复</span>
            </div>
          </div>
          <div v-if="activeReply === c.id" class="reply-input-row">
            <input v-model="replyText[c.id]" :placeholder="'回复 ' + c.userName + '...'"
              @keyup.enter="submitReply(c.id)" />
            <button @click="submitReply(c.id)">发送</button>
          </div>
        </div>
      </template>

      <div v-if="!flatComments.length" style="text-align:center;color:var(--sub);padding:20px">暂无评论，来说点什么吧</div>
    </div>

    <div class="bottom-input">
      <input v-model="mainComment" placeholder="写下你的评论..." @keyup.enter="submitMain" />
      <button @click="submitMain">&rarr;</button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { noteApi } from '@/api/note'
import { commentApi } from '@/api/comment'

const route = useRoute()
const note = ref(null)
const mainComment = ref('')
const activeReply = ref(null)
const replyText = reactive({})

const flatComments = ref([])
const totalComments = computed(() => flatComments.value.length)

function flattenComments(tree, indent = 0) {
  const result = []
  for (const c of tree) {
    result.push({ ...c, userName: c.username || c.userName, replyToUserName: c.replyToUsername || c.replyToUserName, indent })
    if (c.children?.length) {
      result.push(...flattenComments(c.children, indent + 1))
    }
  }
  return result
}

const avColors = ['#52C4A0', '#FFB7B2', '#3A8F8F', '#F0A050', '#8BA89A', '#E88D72']
function avColor(name) {
  if (!name) return avColors[0]
  return avColors[name.charCodeAt(0) % avColors.length]
}
function fmtTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return t.substring(0, 10)
}

onMounted(async () => {
  const id = Number(route.params.id)
  if (id) {
    try {
      note.value = await noteApi.detail(id)
      const tree = await commentApi.list(id)
      flatComments.value = flattenComments(tree || [])
    } catch { /* 错误已在拦截器处理 */ }
  }
})

function toggleReplyInput(id) {
  activeReply.value = activeReply.value === id ? null : id
}
async function submitReply(parentId) {
  const text = replyText[parentId]?.trim()
  if (!text) return
  const parent = flatComments.value.find(c => c.id === parentId)
  try {
    await commentApi.create({
      noteId: note.value.id,
      content: text,
      parentId,
      replyToUserId: parent?.userId
    })
    replyText[parentId] = ''
    activeReply.value = null
    ElMessage.success('回复成功')
    const tree = await commentApi.list(note.value.id)
    flatComments.value = flattenComments(tree || [])
  } catch { /* 错误已在拦截器处理 */ }
}
async function submitMain() {
  const text = mainComment.value.trim()
  if (!text) return
  try {
    await commentApi.create({ noteId: note.value.id, content: text })
    mainComment.value = ''
    ElMessage.success('评论成功')
    const tree = await commentApi.list(note.value.id)
    flatComments.value = flattenComments(tree || [])
  } catch { /* 错误已在拦截器处理 */ }
}
</script>

<style scoped>
.page {
  padding-bottom: 60px
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: rgba(255, 255, 255, .95);
  backdrop-filter: blur(10px);
  position: sticky;
  top: 0;
  z-index: 10;
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  gap: 8px
}

.btn-back {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--primary);
  cursor: pointer;
  font-weight: 500
}

.title {
  font-size: 15px;
  font-weight: 600
}

.content-card {
  margin: 10px 14px 16px;
  padding: 20px 16px;
  background: var(--card);
  border-radius: 18px;
  box-shadow: var(--shadow)
}

.content-card h2 {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px
}

.meta {
  font-size: 11px;
  color: var(--sub);
  margin-bottom: 14px;
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap
}

.author-av {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 10px;
  font-weight: 600
}

.body {
  font-size: 15px;
  line-height: 1.9
}

.body h3 {
  margin-top: 12px
}

.body p {
  margin: 6px 0
}

.tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: 500
}

.tag.g {
  background: rgba(58, 143, 143, .1);
  color: var(--primary)
}

.tag.o {
  background: rgba(240, 160, 80, .12);
  color: var(--accent-deep)
}

.comment-section {
  padding: 0 14px
}

.sh {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700
}

.count {
  font-size: 11px;
  background: rgba(240, 160, 80, .15);
  color: var(--accent-deep);
  padding: 1px 8px;
  border-radius: 10px;
  font-weight: 500
}

.cm {
  background: var(--card);
  border-radius: 14px;
  padding: 12px;
  margin-bottom: 8px;
  box-shadow: var(--shadow);
  cursor: pointer
}

.cm-child {
  margin-left: 32px;
  background: rgba(249, 251, 249, .8);
  box-shadow: none;
  border-left: 2px solid rgba(82, 196, 160, .2)
}

.cm-top {
  display: flex;
  gap: 8px;
  align-items: flex-start
}

.cm-av {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 13px;
  cursor: pointer
}

.cm-child .cm-av {
  width: 26px;
  height: 26px;
  font-size: 11px
}

.cm-body {
  flex: 1;
  min-width: 0
}

.cm-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary);
  cursor: pointer;
  display: inline
}

.cm-badge {
  font-size: 9px;
  background: var(--accent);
  color: #fff;
  padding: 1px 6px;
  border-radius: 6px;
  margin-left: 4px;
  font-weight: 500
}

.cm-text {
  font-size: 13px;
  color: var(--text);
  margin: 4px 0
}

.cm-time {
  font-size: 10px;
  color: var(--sub)
}

.reply-to {
  color: var(--primary);
  font-weight: 500
}

.cm-reply {
  font-size: 11px;
  color: var(--accent-deep);
  cursor: pointer;
  margin-left: 8px;
  font-weight: 500
}

.reply-input-row {
  display: flex;
  gap: 6px;
  margin: 6px 0 0;
  align-items: center
}

.reply-input-row input {
  flex: 1;
  height: 32px;
  border: 1.5px solid rgba(0, 0, 0, .1);
  border-radius: 16px;
  padding: 0 12px;
  font-size: 12px;
  outline: none;
  background: var(--bg)
}

.reply-input-row input:focus {
  border-color: var(--primary)
}

.reply-input-row button {
  height: 32px;
  padding: 0 12px;
  border-radius: 16px;
  background: var(--primary);
  color: #fff;
  border: none;
  font-size: 11px;
  cursor: pointer;
  font-weight: 500
}

.bottom-input {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, .96);
  backdrop-filter: blur(12px);
  padding: 8px 14px;
  display: flex;
  gap: 8px;
  align-items: center;
  border-top: 1px solid rgba(0, 0, 0, .04);
  z-index: 20
}

.bottom-input input {
  flex: 1;
  height: 38px;
  border: 1.5px solid rgba(0, 0, 0, .08);
  border-radius: 20px;
  padding: 0 14px;
  font-size: 13px;
  outline: none;
  background: var(--bg)
}

.bottom-input input:focus {
  border-color: var(--primary)
}

.bottom-input button {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  border: none;
  font-size: 16px;
  cursor: pointer
}
</style>