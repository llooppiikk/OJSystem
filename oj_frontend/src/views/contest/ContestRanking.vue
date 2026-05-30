<template>
  <div v-loading="loading">
    <el-table v-if="rankingData.length" :data="rankingData" stripe size="small" max-height="500">
      <el-table-column type="index" label="排名" width="60" align="center" />
      <el-table-column prop="username" label="用户" width="140" />
      <el-table-column prop="solvedCount" label="解题数" width="80" align="center" />
      <el-table-column label="用时" width="120" align="center">
        <template #default="{ row }">{{ formatSeconds(row.totalTimeSeconds) }}</template>
      </el-table-column>
      <el-table-column
        v-for="pd in problemDisplayIds"
        :key="pd"
        :label="pd"
        width="80"
        align="center"
      >
        <template #default="{ row }">
          <div v-if="row.problemDetails" class="problem-status-cell">
            <template v-for="detail in row.problemDetails" :key="detail.displayId">
              <span v-if="detail.displayId === pd">
                <span v-if="detail.isAccepted" class="ranking-ac">AC</span>
                <span v-else-if="detail.attempts > 0" class="ranking-wa">
                  -{{ detail.attempts }}
                </span>
                <span v-else class="ranking-pending">-</span>
              </span>
            </template>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-else description="暂无排行数据" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getContestRanking } from '../../api/contest'
import { formatSeconds } from '../../utils/format'

const props = defineProps({
  contestId: { type: [String, Number], required: true }
})

const rankingData = ref([])
const loading = ref(false)

const problemDisplayIds = computed(() => {
  const ids = new Set()
  rankingData.value.forEach(r => {
    r.problemDetails?.forEach(p => ids.add(p.displayId))
  })
  return [...ids].sort()
})

async function fetchRanking() {
  loading.value = true
  try {
    const res = await getContestRanking(props.contestId)
    rankingData.value = res.data || []
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(fetchRanking)
</script>

<style scoped>
.problem-status-cell {
  display: flex;
  justify-content: center;
}

.ranking-ac {
  color: #67c23a;
  font-weight: bold;
}

.ranking-wa {
  color: #f56c6c;
  font-weight: bold;
}

.ranking-pending {
  color: #909399;
}
</style>
