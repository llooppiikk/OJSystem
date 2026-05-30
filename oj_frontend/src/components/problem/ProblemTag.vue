<template>
  <el-tag
    v-for="tag in tags"
    :key="tag.id"
    size="small"
    type="info"
    class="problem-tag"
  >
    {{ tag.name }}
  </el-tag>
</template>

<script setup>
defineProps({
  tags: { type: Array, default: () => [] }
})
</script>

<style scoped>
.problem-tag {
  margin-right: 4px;
}
</style>
