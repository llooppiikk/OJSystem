<template>
  <div class="page-container">
    <div class="page-card">
      <h2 class="page-title" style="margin-bottom:20px">比赛列表</h2>

      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="搜索比赛..." clearable style="width:240px" @keyup.enter="search" @clear="search" />
        <el-select v-model="status" placeholder="状态" clearable style="width:140px" @change="search">
          <el-option v-for="(v, k) in CONTEST_STATUS_MAP" :key="k" :label="v.label" :value="Number(k)" />
        </el-select>
        <el-select v-model="type" placeholder="类型" clearable style="width:100px" @change="search">
          <el-option v-for="(v, k) in CONTEST_TYPE_MAP" :key="k" :label="v" :value="Number(k)" />
        </el-select>
        <el-button type="primary" @click="search">搜索</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe @row-click="goDetail" style="cursor:pointer">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="比赛名称" min-width="200" />
        <el-table-column label="类型" width="70" align="center">
          <template #default="{ row }">{{ CONTEST_TYPE_MAP[row.type] || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="CONTEST_STATUS_MAP[row.status]?.type || ''" size="small">
              {{ CONTEST_STATUS_MAP[row.status]?.label || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="170" align="center">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="170" align="center">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="时长" width="90" align="center">
          <template #default="{ row }">{{ formatDuration(row.duration) }}</template>
        </el-table-column>
        <el-table-column prop="createUserName" label="创建者" width="120" align="center" />
        <el-table-column prop="registerCount" label="报名人数" width="90" align="center" />
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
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
import { getContestList } from '../../api/contest'
import { CONTEST_STATUS_MAP, CONTEST_TYPE_MAP } from '../../utils/constants'
import { formatTime, formatDuration } from '../../utils/format'

const router = useRouter()

const tableData = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const keyword = ref('')
const status = ref(null)
const type = ref(null)

function search() {
  pageNum.value = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (keyword.value) params.keyword = keyword.value
    if (status.value !== null && status.value !== '') params.contestStatus = status.value
    if (type.value !== null && type.value !== '') params.type = type.value

    const res = await getContestList(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function goDetail(row) {
  router.push(`/contest/${row.id}`)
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
