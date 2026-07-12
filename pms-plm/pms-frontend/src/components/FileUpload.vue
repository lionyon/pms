<template>
  <el-upload
    :action="uploadUrl"
    :headers="headers"
    :on-success="handleSuccess"
    :on-error="handleError"
    :before-upload="beforeUpload"
    :file-list="fileList"
    :limit="limit"
    :accept="accept"
    drag
  >
    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
    <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
  </el-upload>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'

const props = withDefaults(defineProps<{ limit?: number; accept?: string }>(), { limit: 1, accept: '' })
const emit = defineEmits<{ (e: 'success', url: string): void }>()

const uploadUrl = '/api/file/upload'
const headers = { Authorization: 'Bearer ' + (getToken() || '') }
const fileList = ref<any[]>([])

function beforeUpload(file: File) {
  const maxSize = 100 * 1024 * 1024
  if (file.size > maxSize) { ElMessage.error('文件大小不能超过100MB'); return false }
  return true
}

function handleSuccess(res: any) {
  if (res.code === 200) {
    emit('success', res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function handleError() { ElMessage.error('上传失败') }
</script>
