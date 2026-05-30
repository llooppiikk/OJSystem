<template>
  <div class="page-container">
    <div class="page-card">
      <div class="page-header">
        <h1 class="page-title">题目列表</h1>
      </div>

      <!-- 搜索和过滤 -->
      <div class="filter-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索题目..."
          clearable
          style="width: 240px"
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="difficulty" placeholder="难度" clearable style="width: 140px" @change="search">
          <el-option
            v-for="(label, key) in DIFFICULTY_MAP"
            :key="key"
            :label="label"
            :value="Number(key)"
          />
        </el-select>
        <el-input
          v-model="source"
          placeholder="来源"
          clearable
          style="width: 160px"
          @keyup.enter="search"
          @clear="search"
        />
        <el-button type="primary" @click="search">搜索</el-button>
      </div>

      <!-- 题目表格 -->
      <el-table :data="tableData" v-loading="loading" stripe @row-click="goDetail" style="cursor:pointer">
        <el-table-column prop="problemId" label="编号" width="100" />
        <el-table-column prop="title" label="题目" min-width="200">
          <template #default="{ row }">
            <span class="problem-title">{{ row.title }}</span>
            <ProblemTag :tags="row.tags" />
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="100" align="center">
          <template #default="{ row }">
            <el-tag :color="DIFFICULTY_COLORS[row.difficulty]" effect="dark" size="small">
              {{ DIFFICULTY_MAP[row.difficulty] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="120" align="center" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="limit"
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProblemList } from '../../api/problem'
import { DIFFICULTY_MAP, DIFFICULTY_COLORS } from '../../utils/constants'
import ProblemTag from '../../components/problem/ProblemTag.vue'

const router = useRouter()

const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const limit = ref(20)
const total = ref(0)

const keyword = ref('')
const difficulty = ref(null)
const source = ref('')

function search() {
  currentPage.value = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      currentPage: currentPage.value,
      limit: limit.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (difficulty.value !== null && difficulty.value !== '') params.difficulty = difficulty.value
    if (source.value) params.source = source.value

    const res = await getProblemList(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function goDetail(row) {
  router.push(`/problem/${row.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.problem-title {
  font-weight: 500;
  color: #303133;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
