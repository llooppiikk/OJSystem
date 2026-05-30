<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card">
        <div class="page-header">
          <h2 class="page-title">比赛管理</h2>
          <router-link to="/admin/contest/add">
            <el-button type="primary">创建比赛</el-button>
          </router-link>
        </div>

        <div class="filter-bar">
          <el-input v-model="keyword" placeholder="搜索比赛名称..." clearable style="width:240px" @keyup.enter="search" @clear="search" />
          <el-button type="primary" @click="search">搜索</el-button>
        </div>

        <el-table :data="tableData" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="比赛名称" min-width="200" />
          <el-table-column label="类型" width="70" align="center">
            <template #default="{ row }">{{ CONTEST_TYPE_MAP[row.type] }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="CONTEST_STATUS_MAP[row.status]?.type || ''" size="small">
                {{ CONTEST_STATUS_MAP[row.status]?.label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="开始时间" width="170" align="center">
            <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
          </el-table-column>
          <el-table-column label="结束时间" width="170" align="center">
            <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
          </el-table-column>
          <el-table-column label="可见" width="70" align="center">
            <template #default="{ row }">{{ CONTEST_VISIBLE_MAP[row.visible] || '-' }}</template>
          </el-table-column>
          <el-table-column label="报名" width="70" align="center">
            <template #default="{ row }">{{ row.registerCount || 0 }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <router-link :to="`/admin/contest/edit/${row.id}`">
                <el-button size="small" type="primary" link>编辑</el-button>
              </router-link>
              <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
                <template #reference>
                  <el-button size="small" type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminContestList, deleteContest } from '../../api/admin'
import { CONTEST_STATUS_MAP, CONTEST_TYPE_MAP, CONTEST_VISIBLE_MAP } from '../../utils/constants'
import { formatTime } from '../../utils/format'
import { ElMessage } from 'element-plus'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const tableData = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')

function search() {
  pageNum.value = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (keyword.value) params.keyword = keyword.value
    const res = await getAdminContestList(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteContest(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

onMounted(fetchData)
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
