<template>
  <div class="page-container">
    <div class="page-card">
      <h2 class="page-title" style="margin-bottom:20px">提交记录</h2>

      <!-- 筛选 -->
      <div class="filter-bar">
        <el-input v-model="filters.pid" placeholder="题目ID" clearable style="width:120px" @change="search" />
        <el-input v-model="filters.username" placeholder="用户名" clearable style="width:160px" @change="search" />
        <el-select v-model="filters.status" placeholder="状态" clearable style="width:140px" @change="search">
          <el-option v-for="(v, k) in JUDGE_RESULT" :key="k" :label="v" :value="v" />
        </el-select>
        <el-select v-model="filters.language" placeholder="语言" clearable style="width:100px" @change="search">
          <el-option v-for="l in LANGUAGES" :key="l.value" :label="l.label" :value="l.value" />
        </el-select>
        <el-button @click="search">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe @row-click="goDetail" style="cursor:pointer" :row-class-name="rowClassName">
        <el-table-column prop="id" label="提交ID" width="80" />
        <el-table-column prop="pid" label="题目ID" width="80" />
        <el-table-column prop="title" label="题目标题" min-width="160" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="language" label="语言" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="140" align="center">
          <template #default="{ row }">
            <span
              :style="{ display:'inline-block', padding:'2px 8px', borderRadius:'3px', fontSize:'12px', fontWeight:'bold', color:'#fff', backgroundColor: getJudgeColor(row.status) }"
            >
              {{ getJudgeLabel(row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="timeUsed" label="耗时" width="100" align="center">
          <template #default="{ row }">{{ formatTimeUsed(row.timeUsed) }}</template>
        </el-table-column>
        <el-table-column prop="memoryUsed" label="内存" width="100" align="center">
          <template #default="{ row }">{{ formatMemory(row.memoryUsed) }}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="170" align="center">
          <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="filters.currentPage"
          v-model:page-size="filters.limit"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSubmissionList } from '../../api/judge'
import { JUDGE_RESULT, LANGUAGES, getJudgeLabel, getJudgeColor } from '../../utils/constants'
import { formatTime, formatTimeUsed, formatMemory } from '../../utils/format'

const router = useRouter()

const tableData = ref([])
const loading = ref(false)
const total = ref(0)

const filters = reactive({
  currentPage: 1,
  limit: 20,
  pid: null,
  username: '',
  status: '',
  language: ''
})

function search() {
  filters.currentPage = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      currentPage: filters.currentPage,
      limit: filters.limit
    }
    if (filters.pid) params.pid = Number(filters.pid)
    if (filters.username) params.username = filters.username
    if (filters.status) params.status = filters.status
    if (filters.language) params.language = filters.language

    const res = await getSubmissionList(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function goDetail(row) {
  router.push(`/submission/${row.id}`)
}

function rowClassName({ row }) {
  const s = row.status
  if (!s) return ''
  if (s === 'AC' || s === 'ACCEPTED' || s === 'COMPLETED') return 'row-ac'
  if (s === 'WA' || s === 'WRONG_ANSWER' || s === 'RE' || s === 'RUNTIME_ERROR' || s === 'CE' || s === 'COMPILE_ERROR') return 'row-wa'
  if (s === 'TLE' || s === 'TIME_LIMIT_EXCEEDED' || s === 'MLE' || s === 'MEMORY_LIMIT_EXCEEDED') return 'row-tle'
  return ''
}

onMounted(fetchData)
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>

<style>
.row-ac td {
  background-color: #f0f9eb !important;
}

.row-wa td {
  background-color: #fef0f0 !important;
}

.row-tle td {
  background-color: #fdf6ec !important;
}
</style>
