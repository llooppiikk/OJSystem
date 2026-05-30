<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card" style="max-width:900px">
        <div class="page-header">
          <h2 class="page-title">测试用例管理 - 题目 #{{ pid }}</h2>
          <router-link to="/admin/problem/manage">
            <el-button>返回题目列表</el-button>
          </router-link>
        </div>

        <!-- 添加测试用例 -->
        <el-card class="add-form" shadow="never">
          <h4 style="margin-bottom:16px">添加测试用例</h4>
          <el-form :model="newCase" label-width="80px">
            <el-form-item label="输入">
              <el-input v-model="newCase.input" type="textarea" :rows="4" placeholder="测试输入" />
            </el-form-item>
            <el-form-item label="输出">
              <el-input v-model="newCase.output" type="textarea" :rows="4" placeholder="期望输出" />
            </el-form-item>
            <el-form-item label="样例">
              <el-switch v-model="newCase.isSample" active-text="公开样例" inactive-text="隐藏用例" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="adding" @click="handleAdd">添加</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 已有测试用例 -->
        <el-table :data="testCases" v-loading="loading" stripe style="margin-top:20px">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="input" label="输入" min-width="200">
            <template #default="{ row }">
              <pre class="case-preview">{{ row.input?.substring(0, 100) }}{{ row.input?.length > 100 ? '...' : '' }}</pre>
            </template>
          </el-table-column>
          <el-table-column prop="output" label="期望输出" min-width="200">
            <template #default="{ row }">
              <pre class="case-preview">{{ row.output?.substring(0, 100) }}{{ row.output?.length > 100 ? '...' : '' }}</pre>
            </template>
          </el-table-column>
          <el-table-column label="样例" width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isSample ? 'success' : 'info'" size="small">
                {{ row.isSample ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row }">
              <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
                <template #reference>
                  <el-button size="small" type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProblemTestCases } from '../../api/problem'
import { addTestCase, deleteTestCase } from '../../api/admin'
import { ElMessage } from 'element-plus'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const route = useRoute()
const pid = route.params.id

const testCases = ref([])
const loading = ref(false)
const adding = ref(false)

const newCase = reactive({
  input: '',
  output: '',
  isSample: false
})

async function fetchTestCases() {
  loading.value = true
  try {
    const res = await getProblemTestCases(pid)
    testCases.value = res.data || []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleAdd() {
  if (!newCase.input || !newCase.output) {
    ElMessage.warning('请填写输入和输出')
    return
  }
  adding.value = true
  try {
    await addTestCase({ pid: Number(pid), input: newCase.input, output: newCase.output, isSample: newCase.isSample ? 1 : 0 })
    ElMessage.success('添加成功')
    newCase.input = ''
    newCase.output = ''
    newCase.isSample = false
    fetchTestCases()
  } catch {
    // handled by interceptor
  } finally {
    adding.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteTestCase(id)
    ElMessage.success('删除成功')
    fetchTestCases()
  } catch {
    // handled by interceptor
  }
}

onMounted(fetchTestCases)
</script>

<style scoped>
.add-form {
  background: #fafafa;
  border: 1px solid #e4e7ed;
}

.case-preview {
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 60px;
  overflow: hidden;
  color: #606266;
}
</style>
