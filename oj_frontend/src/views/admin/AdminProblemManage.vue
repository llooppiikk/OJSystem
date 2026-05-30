<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card">
        <div class="page-header">
          <h2 class="page-title">题目管理</h2>
          <router-link to="/admin/problem/add">
            <el-button type="primary">添加题目</el-button>
          </router-link>
        </div>

        <div class="filter-bar">
          <el-input v-model="keyword" placeholder="搜索..." clearable style="width:240px" @keyup.enter="search" @clear="search" />
          <el-select v-model="status" placeholder="可见性" clearable style="width:140px" @change="search">
            <el-option label="公开" value="0" />
            <el-option label="私有" value="1" />
            <el-option label="比赛中" value="3" />
          </el-select>
          <el-button type="primary" @click="search">搜索</el-button>
        </div>

        <el-table :data="tableData" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="problemId" label="编号" width="100" />
          <el-table-column prop="title" label="题目" min-width="200" />
          <el-table-column label="难度" width="80" align="center">
            <template #default="{ row }">
              <el-tag :color="DIFFICULTY_COLORS[row.difficulty]" effect="dark" size="small">
                {{ DIFFICULTY_MAP[row.difficulty] }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="source" label="来源" width="100" align="center" />
          <el-table-column label="可见" width="70" align="center">
            <template #default="{ row }">{{ row.status === '0' ? '公开' : row.status === '1' ? '私有' : '比赛中' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="280" align="center" fixed="right">
            <template #default="{ row }">
              <router-link :to="`/admin/problem/edit/${row.id}`">
                <el-button size="small" type="primary" link>编辑</el-button>
              </router-link>
              <router-link :to="`/admin/problem/${row.id}/test-cases`">
                <el-button size="small" type="success" link>测试用例</el-button>
              </router-link>
              <el-popconfirm title="确定删除该题目？" @confirm="handleDelete(row.id)">
                <template #reference>
                  <el-button size="small" type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>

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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProblemList } from '../../api/problem'
import { deleteProblem } from '../../api/admin'
import { DIFFICULTY_MAP, DIFFICULTY_COLORS } from '../../utils/constants'
import { ElMessage } from 'element-plus'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const limit = ref(20)
const total = ref(0)
const keyword = ref('')
const status = ref('')

function search() {
  currentPage.value = 1
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const params = { currentPage: currentPage.value, limit: limit.value }
    if (keyword.value) params.keyword = keyword.value
    if (status.value !== '') params.problemVisible = status.value === '0'

    const res = await getProblemList(params)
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
    await deleteProblem(id)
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
