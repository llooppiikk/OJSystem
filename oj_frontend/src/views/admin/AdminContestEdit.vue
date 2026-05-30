<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card" style="max-width:700px">
        <h2 class="page-title" style="margin-bottom:24px">{{ isEdit ? '编辑比赛' : '创建比赛' }}</h2>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" v-loading="pageLoading">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="比赛标题" />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="比赛描述 (Markdown)" />
          </el-form-item>
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="form.startTime"
              type="datetime"
              placeholder="选择开始时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DDTHH:mm:ss"
            />
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="form.endTime"
              type="datetime"
              placeholder="选择结束时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DDTHH:mm:ss"
            />
          </el-form-item>
          <el-form-item label="时长(分钟)" prop="duration">
            <el-input-number v-model="form.duration" :min="1" />
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-radio-group v-model="form.type">
              <el-radio :value="0">ACM</el-radio>
              <el-radio :value="1">IOI</el-radio>
              <el-radio :value="2">OI</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="可见性" prop="visible">
            <el-radio-group v-model="form.visible">
              <el-radio :value="0">公开</el-radio>
              <el-radio :value="1">私有</el-radio>
              <el-radio :value="2">密码保护</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="form.visible === 2" label="密码" prop="password">
            <el-input v-model="form.password" placeholder="比赛密码" show-password />
          </el-form-item>

          <!-- 题目管理（仅编辑模式） -->
          <el-form-item v-if="isEdit" label="比赛题目">
            <div class="problem-section">
              <el-table :data="contestProblems" stripe size="small" style="margin-bottom:12px" empty-text="暂无题目">
                <el-table-column prop="displayId" label="题号" width="80" />
                <el-table-column prop="title" label="题目标题" min-width="180" />
                <el-table-column prop="pid" label="题目ID" width="80" />
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ row }">
                    <el-popconfirm title="确定移除此题？" @confirm="handleRemoveProblem(row.pid)">
                      <template #reference>
                        <el-button size="small" type="danger" link>移除</el-button>
                      </template>
                    </el-popconfirm>
                  </template>
                </el-table-column>
              </el-table>
              <div class="add-problem-form">
                <el-input v-model="newProblemPid" placeholder="题目ID" size="small" style="width:120px" />
                <el-input v-model="newProblemDisplayId" placeholder="显示编号(如A)" size="small" style="width:130px;margin-left:8px" />
                <el-button size="small" type="primary" :disabled="!newProblemPid || !newProblemDisplayId" @click="handleAddProblem" style="margin-left:8px">
                  添加题目
                </el-button>
              </div>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave">
              {{ isEdit ? '保存修改' : '创建比赛' }}
            </el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getContestDetail, getContestProblems } from '../../api/contest'
import { createContest, updateContest, addProblemToContest, removeProblemFromContest } from '../../api/admin'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const saving = ref(false)
const pageLoading = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null,
  title: '',
  description: '',
  startTime: '',
  endTime: '',
  duration: 120,
  type: 0,
  visible: 0,
  password: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  duration: [{ required: true, message: '请输入时长', trigger: 'blur' }],
  visible: [{ required: true, message: '请选择可见性', trigger: 'change' }]
}

// 题目管理
const contestProblems = ref([])
const newProblemPid = ref('')
const newProblemDisplayId = ref('')

async function fetchContestProblems() {
  const contestId = Number(route.params.id)
  if (!isEdit.value || !contestId) return
  try {
    const res = await getContestProblems(contestId)
    contestProblems.value = res.data || []
  } catch { /* handled by interceptor */ }
}

async function handleAddProblem() {
  const pid = Number(newProblemPid.value)
  const displayId = newProblemDisplayId.value.trim()
  if (!pid || !displayId) return
  try {
    await addProblemToContest(form.id, pid, displayId)
    ElMessage.success('题目添加成功')
    newProblemPid.value = ''
    newProblemDisplayId.value = ''
    await fetchContestProblems()
  } catch { /* handled by interceptor */ }
}

async function handleRemoveProblem(pid) {
  try {
    await removeProblemFromContest(form.id, pid)
    ElMessage.success('题目已移除')
    contestProblems.value = contestProblems.value.filter(p => p.pid !== pid)
  } catch { /* handled by interceptor */ }
}

async function fetchContest() {
  if (!isEdit.value) return
  pageLoading.value = true
  try {
    const [detailRes] = await Promise.all([
      getContestDetail(route.params.id),
      fetchContestProblems()
    ])
    const data = detailRes.data
    form.id = data.id
    form.title = data.title
    form.description = data.description || ''
    form.startTime = dayjs(data.startTime).format('YYYY-MM-DDTHH:mm:ss')
    form.endTime = dayjs(data.endTime).format('YYYY-MM-DDTHH:mm:ss')
    form.duration = data.duration
    form.type = data.type
    form.visible = data.visible || 0
    form.password = data.password || ''
  } catch {
    // handled by interceptor
  } finally {
    pageLoading.value = false
  }
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const data = { ...form }
    if (!data.id) delete data.id

    if (isEdit.value) {
      await updateContest(data)
      ElMessage.success('更新成功')
    } else {
      await createContest(data)
      ElMessage.success('创建成功')
      router.push('/admin/contest/manage')
    }
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

onMounted(fetchContest)
</script>

<style scoped>
.problem-section {
  width: 100%;
}

.add-problem-form {
  display: flex;
  align-items: center;
}
</style>
