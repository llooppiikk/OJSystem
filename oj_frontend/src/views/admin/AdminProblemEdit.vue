<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card" style="max-width:800px">
        <h2 class="page-title" style="margin-bottom:24px">{{ isEdit ? '编辑题目' : '添加题目' }}</h2>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" v-loading="pageLoading">
          <el-form-item label="题目编号" prop="problemId">
            <el-input v-model="form.problemId" placeholder="如 P0001" />
          </el-form-item>
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="题目标题" />
          </el-form-item>
          <el-form-item label="难度" prop="difficulty">
            <el-select v-model="form.difficulty" placeholder="选择难度">
              <el-option v-for="(v, k) in DIFFICULTY_MAP" :key="k" :label="v" :value="Number(k)" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间限制(ms)" prop="timeLimit">
            <el-input-number v-model="form.timeLimit" :min="100" :step="100" />
          </el-form-item>
          <el-form-item label="内存限制(MB)" prop="memoryLimit">
            <el-input-number v-model="form.memoryLimit" :min="16" :step="16" />
          </el-form-item>
          <el-form-item label="栈限制(MB)" prop="stackLimit">
            <el-input-number v-model="form.stackLimit" :min="0" :step="16" />
          </el-form-item>
          <el-form-item label="可见性" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio value="0">公开</el-radio>
              <el-radio value="1">私有</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="来源">
            <el-input v-model="form.source" placeholder="题目来源" />
          </el-form-item>
          <el-form-item label="题目描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="6" placeholder="支持 Markdown 格式" />
          </el-form-item>
          <el-form-item label="输入描述">
            <el-input v-model="form.inputDescription" type="textarea" :rows="3" placeholder="支持 Markdown" />
          </el-form-item>
          <el-form-item label="输出描述">
            <el-input v-model="form.outputDescription" type="textarea" :rows="3" placeholder="支持 Markdown" />
          </el-form-item>
          <el-form-item label="提示">
            <el-input v-model="form.hint" type="textarea" :rows="3" placeholder="支持 Markdown" />
          </el-form-item>

          <!-- 标签管理（仅编辑模式） -->
          <el-form-item v-if="isEdit" label="题目标签">
            <div class="tag-section">
              <div class="tag-list">
                <el-tag
                  v-for="tag in currentTags"
                  :key="tag.id"
                  closable
                  :disable-transitions="false"
                  style="margin:0 8px 8px 0"
                  @close="handleRemoveTag(tag.id)"
                >
                  {{ tag.name }}
                </el-tag>
                <span v-if="!currentTags.length" style="color:#909399;font-size:13px">暂无标签</span>
              </div>
              <div class="tag-actions">
                <el-select v-model="selectedTagId" placeholder="选择已有标签" size="small" style="width:200px" clearable>
                  <el-option v-for="t in allTags" :key="t.id" :label="t.name" :value="t.id"
                    :disabled="currentTags.some(ct => ct.id === t.id)" />
                </el-select>
                <el-button size="small" type="primary" :disabled="!selectedTagId" @click="handleAddTag" style="margin-left:8px">
                  添加
                </el-button>
                <el-input v-model="newTagName" placeholder="新标签名" size="small" style="width:160px;margin-left:8px" />
                <el-button size="small" @click="handleCreateTag" :disabled="!newTagName.trim()" style="margin-left:4px">
                  创建并添加
                </el-button>
              </div>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave">
              {{ isEdit ? '保存修改' : '创建题目' }}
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
import { getProblemDetail } from '../../api/problem'
import { addProblem, updateProblem, addTagToProblem, deleteTagFromProblem, getAllTags, createTag } from '../../api/admin'
import { DIFFICULTY_MAP } from '../../utils/constants'
import { ElMessage } from 'element-plus'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const saving = ref(false)
const pageLoading = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null,
  problemId: '',
  title: '',
  difficulty: 0,
  timeLimit: 1000,
  memoryLimit: 256,
  stackLimit: 0,
  status: '0',
  source: '',
  description: '',
  inputDescription: '',
  outputDescription: '',
  hint: ''
})

// 标签管理
const currentTags = ref([])
const allTags = ref([])
const selectedTagId = ref(null)
const newTagName = ref('')

async function fetchAllTags() {
  try {
    const res = await getAllTags()
    allTags.value = res.data || []
  } catch { /* handled by interceptor */ }
}

async function handleAddTag() {
  if (!selectedTagId.value) return
  try {
    await addTagToProblem(form.id, selectedTagId.value)
    ElMessage.success('标签添加成功')
    const tag = allTags.value.find(t => t.id === selectedTagId.value)
    if (tag) currentTags.value.push({ ...tag })
    selectedTagId.value = null
  } catch { /* handled by interceptor */ }
}

async function handleRemoveTag(tagId) {
  try {
    await deleteTagFromProblem(form.id, tagId)
    ElMessage.success('标签已移除')
    currentTags.value = currentTags.value.filter(t => t.id !== tagId)
  } catch { /* handled by interceptor */ }
}

async function handleCreateTag() {
  const name = newTagName.value.trim()
  if (!name) return
  try {
    await createTag(name)
    ElMessage.success('标签创建成功')
    newTagName.value = ''
    await fetchAllTags()
  } catch { /* handled by interceptor */ }
}

const rules = {
  problemId: [{ required: true, message: '请输入题目编号', trigger: 'blur' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  timeLimit: [{ required: true, message: '请输入时间限制', trigger: 'blur' }],
  memoryLimit: [{ required: true, message: '请输入内存限制', trigger: 'blur' }],
  status: [{ required: true, message: '请选择可见性', trigger: 'change' }],
  description: [{ required: true, message: '请输入题目描述', trigger: 'blur' }]
}

async function fetchProblem() {
  if (!isEdit.value) return
  pageLoading.value = true
  try {
    const [problemRes] = await Promise.all([
      getProblemDetail(route.params.id),
      fetchAllTags()
    ])
    const data = problemRes.data
    Object.assign(form, data)
    currentTags.value = data.tags || []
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
    if (isEdit.value) {
      await updateProblem(data)
      ElMessage.success('更新成功')
    } else {
      await addProblem(data)
      ElMessage.success('创建成功')
      router.push('/admin/problem/manage')
    }
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

onMounted(fetchProblem)
</script>

<style scoped>
.tag-section {
  width: 100%;
}

.tag-list {
  margin-bottom: 10px;
  min-height: 28px;
}

.tag-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
</style>
