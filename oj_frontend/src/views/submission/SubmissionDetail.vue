<template>
  <div class="page-container">
    <div v-loading="loading" class="page-card" style="max-width:900px;margin:0 auto" :style="cardStyle">
      <div style="margin-bottom:16px">
        <el-button @click="$router.back()" text>
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
      </div>
      <h2 class="page-title" style="margin-bottom:20px">
        提交 #{{ submission?.id }}
        <span
          :style="{ display:'inline-block', padding:'4px 14px', borderRadius:'4px', fontSize:'16px', fontWeight:'bold', color:'#fff', backgroundColor: getJudgeColor(submission?.status), marginLeft:'12px' }"
        >
          {{ getJudgeLabel(submission?.status) }}
        </span>
      </h2>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="题目">
          <router-link :to="`/problem/${submission?.pid}`" style="color:#409eff">
            {{ submission?.title }} (#{{ submission?.pid }})
          </router-link>
        </el-descriptions-item>
        <el-descriptions-item label="用户">{{ submission?.username }}</el-descriptions-item>
        <el-descriptions-item label="语言">{{ submission?.language }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ formatTimeUsed(submission?.timeUsed) }}</el-descriptions-item>
        <el-descriptions-item label="内存">{{ formatMemory(submission?.memoryUsed) }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(submission?.submitTime) }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="submission?.errorMessage" class="error-section">
        <h4>错误信息</h4>
        <pre>{{ submission.errorMessage }}</pre>
      </div>

      <div class="code-section">
        <h4>代码</h4>
        <pre class="code-block"><code>{{ submission?.code }}</code></pre>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSubmissionDetail } from '../../api/judge'
import { getJudgeLabel, getJudgeColor, getJudgeBg } from '../../utils/constants'
import { formatTime, formatTimeUsed, formatMemory } from '../../utils/format'

const route = useRoute()
const submission = ref(null)
const loading = ref(false)

const cardStyle = computed(() => ({
  borderLeft: '4px solid ' + getJudgeColor(submission.value?.status),
  background: getJudgeBg(submission.value?.status)
}))

async function fetchDetail() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getSubmissionDetail(id)
    submission.value = res.data
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(fetchDetail)
</script>

<style scoped>
.error-section {
  margin-top: 20px;
}

.error-section h4,
.code-section h4 {
  margin-bottom: 8px;
}

.error-section pre {
  background: #fef0f0;
  color: #f56c6c;
  padding: 12px;
  border-radius: 4px;
  font-size: 13px;
  white-space: pre-wrap;
}

.code-block {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 16px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 14px;
  overflow-x: auto;
  max-height: 500px;
  overflow-y: auto;
}
</style>
