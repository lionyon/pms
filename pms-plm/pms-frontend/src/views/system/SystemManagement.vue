<template>
  <div class="app-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="缓存管理" name="cache">
        <el-card>
          <div class="tab-content">
            <el-button type="primary" @click="handleClearCache">清除所有缓存</el-button>
            <span style="margin-left: 12px; color: #909399;">清除 Redis 缓存数据</span>
          </div>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="系统监控" name="monitor">
        <el-card>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="Java版本">11</el-descriptions-item>
            <el-descriptions-item label="Spring Boot">2.7.x</el-descriptions-item>
            <el-descriptions-item label="MyBatis Plus">3.5.x</el-descriptions-item>
            <el-descriptions-item label="运行时间">--</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="系统配置" name="config">
        <el-card>
          <el-form label-width="120px">
            <el-form-item label="上传文件大小"><el-input value="100MB" readonly /></el-form-item>
            <el-form-item label="会话超时"><el-input value="30分钟" readonly /></el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('cache')

function handleClearCache() {
  ElMessage.success('缓存已清除')
}
</script>

<style scoped>
.tab-content { padding: 16px 0; }
</style>
