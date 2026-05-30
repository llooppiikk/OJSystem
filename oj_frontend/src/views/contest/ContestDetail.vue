<template>
  <div class="page-container">
    <div v-loading="loading">
      <!-- 比赛信息头部 -->
      <div class="page-card contest-header">
        <div class="contest-header-top">
          <h2>{{ contest?.title }}</h2>
          <el-tag :type="CONTEST_STATUS_MAP[contest?.status]?.type || ''" size="large">
            {{ CONTEST_STATUS_MAP[contest?.status]?.label }}
          </el-tag>
          <el-tag type="info" size="large">{{ CONTEST_TYPE_MAP[contest?.type] }}</el-tag>
          <el-tag v-if="contest?.visible === 1" type="warning" size="large">私有</el-tag>
        </div>
        <div class="contest-meta">
          <span>开始: {{ formatTime(contest?.startTime) }}</span>
          <span>结束: {{ formatTime(contest?.endTime) }}</span>
          <span>时长: {{ formatDuration(contest?.duration) }}</span>
          <span>创建者: {{ contest?.createUserName }}</span>
          <span>报名人数: {{ contest?.registerCount }}</span>
        </div>
        <div v-if="contest?.status === 1" class="contest-countdown">
          {{ countdownText }}
        </div>
        <div v-if="contest?.description" class="contest-desc">
          <MarkdownViewer :content="contest.description" />
        </div>
        <div class="contest-actions">
          <el-button
            v-if="!registered && authStore.isLoggedIn && contest?.status !== 2"
            type="primary"
            :loading="registering"
            @click="handleRegister"
          >
            报名参赛
          </el-button>
          <el-tag v-if="registered" type="success">已报名</el-tag>
          <el-button @click="showRanking = true">查看排行</el-button>
        </div>
      </div>

      <!-- 比赛题目 -->
      <div v-if="contestProblems.length" class="page-card" style="margin-top:16px">
        <h3 style="margin-bottom:16px">比赛题目</h3>
        <el-table :data="contestProblems" stripe>
          <el-table-column label="题号" width="80" align="center">
            <template #default="{ row }">
              <el-tag>{{ row.displayId }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="题目" min-width="200">
            <template #default="{ row }">
              <router-link :to="`/problem/${row.pid}`" style="color:#409eff">{{ row.title }}</router-link>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openAnswer(row)">答题</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 答题弹窗 -->
      <el-dialog v-model="answerVisible" :title="`答题: ${currentProblem?.displayId}. ${currentProblem?.title}`" width="960px" destroy-on-close>
        <div v-loading="loadingProblem" class="answer-dialog">
          <div v-if="problemDetail" class="answer-problem">
            <div class="answer-problem-meta">
              <span v-if="problemDetail.timeLimit">时间限制: {{ problemDetail.timeLimit }}ms</span>
              <span v-if="problemDetail.memoryLimit">内存限制: {{ problemDetail.memoryLimit }}MB</span>
              <span>难度: {{ problemDetail.difficulty }}</span>
            </div>
            <MarkdownViewer :content="problemDetail.description" />
            <div v-if="problemDetail.inputDescription">
              <h4>输入描述</h4>
              <MarkdownViewer :content="problemDetail.inputDescription" />
            </div>
            <div v-if="problemDetail.outputDescription">
              <h4>输出描述</h4>
              <MarkdownViewer :content="problemDetail.outputDescription" />
            </div>
            <div v-if="problemDetail.examples && problemDetail.examples.length" class="answer-examples">
              <h4>样例</h4>
              <div v-for="(example, index) in problemDetail.examples" :key="index" class="answer-example-item">
                <div><strong>输入:</strong></div>
                <pre>{{ example.input }}</pre>
                <div><strong>输出:</strong></div>
                <pre>{{ example.output }}</pre>
              </div>
            </div>
            <div v-if="problemDetail.hint">
              <h4>提示</h4>
              <MarkdownViewer :content="problemDetail.hint" />
            </div>
          </div>
          <div class="answer-editor">
            <CodeEditor v-model="code" v-model:language="language" />
          </div>
        </div>
        <template #footer>
          <el-button @click="answerVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleContestSubmit">提交</el-button>
        </template>
      </el-dialog>

      <!-- 排行榜弹窗 -->
      <el-dialog v-model="showRanking" title="排行榜" width="900px" destroy-on-close>
        <ContestRankingView :contest-id="contest?.id" />
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { getContestDetail, getContestProblems, registerContest, submitContestCode } from '../../api/contest'
import { getProblemDetail } from '../../api/problem'
import { CONTEST_STATUS_MAP, CONTEST_TYPE_MAP } from '../../utils/constants'
import { formatTime, formatDuration } from '../../utils/format'
import { ElMessage } from 'element-plus'
import MarkdownViewer from '../../components/common/MarkdownViewer.vue'
import CodeEditor from '../../components/common/CodeEditor.vue'
import ContestRankingView from './ContestRanking.vue'

const route = useRoute()
const authStore = useAuthStore()

const contest = ref(null)
const contestProblems = ref([])
const registered = ref(false)
const loading = ref(false)
const registering = ref(false)
const countdownText = ref('')
let countdownTimer = null

// 答题相关
const answerVisible = ref(false)
const currentProblem = ref(null)
const problemDetail = ref(null)
const loadingProblem = ref(false)
const code = ref('')
const language = ref('Java')
const submitting = ref(false)
const showRanking = ref(false)

async function fetchContest() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    // 先加载比赛详情（保证页面始终能显示）
    const detailRes = await getContestDetail(id)
    contest.value = detailRes.data
    startCountdown()
    // 题目列表单独加载，失败不影响详情页
    try {
      const problemsRes = await getContestProblems(id)
      contestProblems.value = problemsRes.data || []
    } catch {
      contestProblems.value = []
    }
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function startCountdown() {
  if (!contest.value || contest.value.status !== 1) return
  clearInterval(countdownTimer)

  // 用服务端返回的 remainingSeconds 作为初始值，避免客户端时区差异
  let remaining = contest.value.remainingSeconds
  if (remaining == null) return

  function update() {
    if (remaining <= 0) {
      countdownText.value = '个人时间已耗尽'
      clearInterval(countdownTimer)
      return
    }
    const h = Math.floor(remaining / 3600)
    const m = Math.floor((remaining % 3600) / 60)
    const s = remaining % 60
    countdownText.value = `剩余时间: ${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
    remaining--
  }
  update()
  countdownTimer = setInterval(update, 1000)
}

async function handleRegister() {
  registering.value = true
  try {
    await registerContest(contest.value.id)
    registered.value = true
    ElMessage.success('报名成功')
  } catch {
    // handled by interceptor
  } finally {
    registering.value = false
  }
}

async function openAnswer(problem) {
  currentProblem.value = problem
  problemDetail.value = null
  code.value = ''
  language.value = 'Java'
  answerVisible.value = true
  loadingProblem.value = true
  try {
    const res = await getProblemDetail(problem.pid)
    problemDetail.value = res.data
  } catch {
    problemDetail.value = null
  } finally {
    loadingProblem.value = false
  }
}

async function handleContestSubmit() {
  if (!code.value.trim()) {
    ElMessage.warning('请输入代码')
    return
  }
  submitting.value = true
  try {
    await submitContestCode(contest.value.id, {
      pid: currentProblem.value.pid,
      code: code.value,
      language: language.value
    })
    ElMessage.success('提交成功')
    answerVisible.value = false
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(fetchContest)

onUnmounted(() => {
  clearInterval(countdownTimer)
})
</script>

<style scoped>
.contest-header-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.contest-header-top h2 {
  font-size: 22px;
  margin-right: 8px;
}

.contest-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #606266;
  flex-wrap: wrap;
}

.contest-countdown {
  margin-top: 16px;
  font-size: 22px;
  font-weight: bold;
  color: #e6a23c;
  font-variant-numeric: tabular-nums;
}

.contest-desc {
  margin-top: 16px;
  color: #606266;
}

.contest-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  align-items: center;
}

.answer-dialog {
  max-height: 70vh;
  overflow-y: auto;
}

.answer-problem-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.answer-problem h4 {
  margin: 16px 0 8px;
  font-size: 15px;
}

.answer-examples {
  margin-top: 16px;
}

.answer-example-item {
  margin-bottom: 12px;
}

.answer-example-item pre {
  background: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
  margin: 4px 0 12px;
  font-size: 13px;
  white-space: pre-wrap;
  word-break: break-all;
}

.answer-editor {
  margin-top: 16px;
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
}
</style>
