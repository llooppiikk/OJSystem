<template>
  <div class="page-container">
    <div v-if="problem" class="problem-detail-layout">
      <!-- 左侧：题目描述 -->
      <div class="problem-left">
        <div class="page-card">
          <h1 class="problem-title">{{ problem.problemId }}. {{ problem.title }}</h1>

          <div class="problem-meta">
            <el-tag :color="DIFFICULTY_COLORS[problem.difficulty]" effect="dark" size="small">
              {{ DIFFICULTY_MAP[problem.difficulty] || '-' }}
            </el-tag>
            <span>时间限制: {{ problem.timeLimit }}ms</span>
            <span>内存限制: {{ problem.memoryLimit }}MB</span>
            <span v-if="problem.stackLimit">栈限制: {{ problem.stackLimit }}MB</span>
            <span v-if="problem.source">来源: {{ problem.source }}</span>
          </div>

          <div class="problem-tags">
            <ProblemTag :tags="problem.tags" />
          </div>

          <!-- 题目描述 -->
          <section class="problem-section">
            <h3>题目描述</h3>
            <MarkdownViewer :content="problem.description" />
          </section>

          <!-- 输入描述 -->
          <section v-if="problem.inputDescription" class="problem-section">
            <h3>输入格式</h3>
            <MarkdownViewer :content="problem.inputDescription" />
          </section>

          <!-- 输出描述 -->
          <section v-if="problem.outputDescription" class="problem-section">
            <h3>输出格式</h3>
            <MarkdownViewer :content="problem.outputDescription" />
          </section>

          <!-- 样例 -->
          <section v-if="problem.examples?.length" class="problem-section">
            <h3>样例</h3>
            <div v-for="(ex, i) in problem.examples" :key="i" class="sample-case">
              <div class="sample-item">
                <div class="sample-label">输入 #{{ i + 1 }}</div>
                <pre>{{ ex.input }}</pre>
              </div>
              <div class="sample-item">
                <div class="sample-label">输出 #{{ i + 1 }}</div>
                <pre>{{ ex.output }}</pre>
              </div>
            </div>
          </section>

          <!-- 提示 -->
          <section v-if="problem.hint" class="problem-section">
            <h3>提示</h3>
            <MarkdownViewer :content="problem.hint" />
          </section>
        </div>
      </div>

      <!-- 右侧：代码编辑器 + 提交 -->
      <div class="problem-right">
        <div class="page-card">
          <h3>提交代码</h3>
          <CodeEditor
            v-model="code"
            v-model:language="language"
          />
          <div class="submit-actions">
            <template v-if="authStore.hasPermission('problem:submit')">
              <el-button
                type="success"
                :loading="sampleLoading"
                @click="handleTestSample"
              >
                测试样例
              </el-button>
              <el-button
                type="primary"
                :loading="submitLoading"
                @click="handleSubmit"
              >
                提交
              </el-button>
            </template>
            <el-tooltip v-if="!authStore.isLoggedIn" content="请先登录后提交" placement="top">
              <router-link to="/login">
                <el-button type="primary" plain>登录后提交</el-button>
              </router-link>
            </el-tooltip>
          </div>

          <!-- 样例测试结果 -->
          <div v-if="sampleResult" class="sample-result" :style="{ background: getJudgeBg(sampleResult.status), padding: '12px', borderRadius: '6px', borderLeft: '4px solid ' + getJudgeColor(sampleResult.status) }">
            <h4>样例测试结果</h4>
            <span
              class="result-tag"
              :style="{ display:'inline-block', padding:'4px 14px', borderRadius:'4px', fontSize:'16px', fontWeight:'bold', color:'#fff', backgroundColor: getJudgeColor(sampleResult.status) }"
            >
              {{ getJudgeLabel(sampleResult.status) }}
            </span>
            <p v-if="sampleResult.errorMessage" class="error-msg">{{ sampleResult.errorMessage }}</p>
            <div v-if="sampleResult.timeUsed !== undefined" class="result-stats">
              耗时: {{ formatTimeUsed(sampleResult.timeUsed) }} | 内存: {{ formatMemory(sampleResult.memoryUsed) }}
            </div>
            <div v-if="sampleResult.testCaseResults?.length" class="case-results">
              <div v-for="(r, i) in sampleResult.testCaseResults" :key="i" class="case-row" :style="{ background: getJudgeBg(r.status), padding: '4px 8px', borderRadius: '4px' }">
                <span class="case-index">#{{ r.index }}</span>
                <span :style="{ display:'inline-block', padding:'2px 8px', borderRadius:'3px', fontSize:'12px', fontWeight:'bold', color:'#fff', backgroundColor: getJudgeColor(r.status) }">
                  {{ getJudgeLabel(r.status) }}
                </span>
                <span>耗时: {{ formatTimeUsed(r.timeUsed) }}</span>
                <span>内存: {{ formatMemory(r.memoryUsed) }}</span>
                <span v-if="r.errorMessage" class="case-error">{{ r.errorMessage }}</span>
              </div>
            </div>
          </div>

          <!-- 提交结果 -->
          <div v-if="submitId" class="submit-result">
            <div v-if="isPolling" class="judging-state">
              <div class="judging-header">
                <el-icon class="is-loading" :size="20"><Loading /></el-icon>
                <span class="judging-text">判题中...</span>
              </div>
              <p class="judging-hint">提交 #{{ submitId }} 正在评测中，请稍候</p>
            </div>
            <div v-else class="judge-complete" :style="{ background: getJudgeBg(submitResult.status), borderRadius: '6px', borderLeft: '4px solid ' + getJudgeColor(submitResult.status), padding: '16px' }">
              <div class="complete-header">
                <span :style="{ display:'inline-block', padding:'4px 14px', borderRadius:'4px', fontSize:'16px', fontWeight:'bold', color:'#fff', backgroundColor: getJudgeColor(submitResult.status) }">
                  {{ getJudgeLabel(submitResult.status) }}
                </span>
                <span class="complete-id">提交 #{{ submitId }}</span>
              </div>
              <div v-if="submitResult.timeUsed != null" class="complete-stats">
                耗时: {{ formatTimeUsed(submitResult.timeUsed) }} | 内存: {{ formatMemory(submitResult.memoryUsed) }}
              </div>
              <p v-if="submitResult.errorMessage" class="error-msg">{{ submitResult.errorMessage }}</p>
              <div class="complete-action">
                <el-button type="primary" size="small" @click="$router.push(`/submission/${submitId}`)">
                  查看提交详情
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onDeactivated, onActivated } from 'vue'

defineOptions({ name: 'ProblemDetail' })
import { useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { getProblemDetail } from '../../api/problem'
import { submitCode, testSample, getSubmissionDetail } from '../../api/judge'
import { DIFFICULTY_MAP, DIFFICULTY_COLORS, getJudgeLabel, getJudgeColor, getJudgeBg } from '../../utils/constants'
import { formatTimeUsed, formatMemory } from '../../utils/format'
import { ElMessage } from 'element-plus'
import ProblemTag from '../../components/problem/ProblemTag.vue'
import MarkdownViewer from '../../components/common/MarkdownViewer.vue'
import CodeEditor from '../../components/common/CodeEditor.vue'

const route = useRoute()
const authStore = useAuthStore()

const problem = ref(null)
const code = ref('')
const language = ref('Java')
const sampleLoading = ref(false)
const submitLoading = ref(false)
const sampleResult = ref(null)
const submitId = ref(null)
const submitResult = ref({})
const isPolling = ref(false)
let pollingTimer = null

async function fetchProblem() {
  const id = Number(route.params.id)
  if (!id) return
  try {
    const res = await getProblemDetail(id)
    problem.value = res.data
  } catch {
    // handled by interceptor
  }
}

async function handleTestSample() {
  if (!code.value.trim()) {
    ElMessage.warning('请输入代码')
    return
  }
  sampleLoading.value = true
  sampleResult.value = null
  try {
    const pid = problem.value.id
    const res = await testSample({ pid, code: code.value, language: language.value })
    sampleResult.value = res.data
  } catch {
    // handled by interceptor
  } finally {
    sampleLoading.value = false
  }
}

function stopPolling() {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
  isPolling.value = false
}

async function pollSubmission() {
  if (!submitId.value) return
  try {
    const res = await getSubmissionDetail(submitId.value)
    const data = res.data
    submitResult.value = data
    const s = data.status
    if (s && s !== 'PENDING' && s !== 'JUDGING' && s !== 'Pending' && s !== 'Judging') {
      stopPolling()
    }
  } catch {
    stopPolling()
  }
}

function startPolling() {
  stopPolling()
  isPolling.value = true
  submitResult.value = {}
  pollSubmission()
  pollingTimer = setInterval(pollSubmission, 2000)
}

async function handleSubmit() {
  if (!code.value.trim()) {
    ElMessage.warning('请输入代码')
    return
  }
  submitLoading.value = true
  submitId.value = null
  submitResult.value = {}
  try {
    const pid = problem.value.id
    const res = await submitCode({ pid, code: code.value, language: language.value })
    submitId.value = res.data
    ElMessage.success('提交成功')
    startPolling()
  } catch {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

function resetState() {
  stopPolling()
  problem.value = null
  code.value = ''
  sampleResult.value = null
  submitId.value = null
  submitResult.value = {}
}

onMounted(() => {
  fetchProblem()
})

// 直接在两道题之间跳转时（如关联推荐），watch 检测 id 变化
watch(() => route.params.id, (newId, oldId) => {
  if (oldId && String(newId) !== String(oldId)) {
    resetState()
    fetchProblem()
  }
})

// keep-alive 重新激活时：从其他页面（题目列表/提交详情）回到题目页
onActivated(() => {
  const routeId = Number(route.params.id)
  if (routeId && routeId !== problem.value?.id) {
    resetState()
    fetchProblem()
  }
})

onDeactivated(() => {
  stopPolling()
})
</script>

<style scoped>
.problem-detail-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.problem-left {
  flex: 1;
  min-width: 0;
}

.problem-right {
  width: 460px;
  flex-shrink: 0;
  position: sticky;
  top: 20px;
}

.problem-title {
  font-size: 22px;
  margin-bottom: 12px;
}

.problem-meta {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.problem-tags {
  margin-bottom: 16px;
}

.problem-section {
  margin-bottom: 24px;
}

.problem-section h3 {
  font-size: 16px;
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid #ebeef5;
}

.sample-case {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.sample-item {
  flex: 1;
}

.sample-label {
  font-weight: 500;
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
}

.sample-item pre {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 13px;
  overflow-x: auto;
  white-space: pre-wrap;
  border: 1px solid #e4e7ed;
}

.submit-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.sample-result,
.submit-result {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.judging-state {
  background: #fdf6ec;
  padding: 16px;
  border-radius: 6px;
  border-left: 4px solid #e6a23c;
}

.judging-header {
  display: flex;
  align-items: center;
}

.judging-text {
  margin-left: 8px;
  font-weight: 500;
  font-size: 15px;
}

.judging-hint {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}

.complete-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.complete-id {
  margin-left: 12px;
  font-size: 14px;
  color: #606266;
}

.complete-stats {
  font-size: 14px;
  color: #303133;
  margin-top: 8px;
}

.complete-action {
  margin-top: 12px;
}

.result-tag {
  margin-bottom: 8px;
}

.error-msg {
  color: #f56c6c;
  font-size: 13px;
  margin-top: 4px;
}

.result-stats {
  font-size: 13px;
  color: #606266;
  margin-top: 4px;
}

.case-results {
  margin-top: 8px;
}

.case-row {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 6px 0;
  font-size: 13px;
  border-bottom: 1px solid #f0f0f0;
}

.case-index {
  font-weight: 500;
  min-width: 24px;
}

.case-error {
  color: #f56c6c;
}

@media (max-width: 960px) {
  .problem-detail-layout {
    flex-direction: column;
  }
  .problem-right {
    width: 100%;
    position: static;
  }
}
</style>
