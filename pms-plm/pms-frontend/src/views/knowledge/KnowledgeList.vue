<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索标题/摘要" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 150px">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增文章</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="viewCount" label="浏览量" width="80" />
      <el-table-column prop="likeCount" label="点赞" width="70" />
      <el-table-column prop="isTop" label="置顶" width="70">
        <template #default="{ row }">{{ row.isTop ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="warning" @click="handleToggleTop(row)">{{ row.isTop ? '取消置顶' : '置顶' }}</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>
    <Pagination v-model:page="query.page" v-model:size="query.size" :total="total" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑文章' : '新增文章'" width="700px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="标签"><el-input v-model="form.tags" placeholder="多个标签用逗号分隔" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getKnowledgePage, createKnowledge, updateKnowledge, deleteKnowledge, topKnowledge, getCategoryTree } from '@/api/modules/knowledge'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const tableData = ref<any[]>([])
const total = ref(0)
const categories = ref<any[]>([])

const query = reactive({ page: 1, size: 10, keyword: '', categoryId: null as any })
const form = reactive({ id: null as any, title: '', categoryId: null as any, summary: '', tags: '', content: '' })
const rules = { title: [{ required: true, message: '请输入标题', trigger: 'blur' }], content: [{ required: true, message: '请输入内容', trigger: 'blur' }] }

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getKnowledgePage(query)
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (e) { /* handled */ } finally { loading.value = false }
}

async function fetchCategories() {
  try {
    const res: any = await getCategoryTree()
    categories.value = flattenTree(res || [])
  } catch (e) { /* ignore */ }
}

function flattenTree(tree: any[]): any[] {
  let result: any[] = []
  for (const node of tree) {
    result.push({ id: node.id, name: node.name })
    if (node.children) result = result.concat(flattenTree(node.children))
  }
  return result
}

function resetQuery() { query.page = 1; query.keyword = ''; query.categoryId = null; fetchData() }

function openDialog(row?: any) {
  isEdit.value = !!row
  if (row) {
    form.id = row.id; form.title = row.title; form.categoryId = row.categoryId
    form.summary = row.summary || ''; form.tags = row.tags || ''; form.content = row.content || ''
  }
  dialogVisible.value = true
}

function resetForm() { form.id = null; form.title = ''; form.categoryId = null; form.summary = ''; form.tags = ''; form.content = '' }

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateKnowledge(form)
      ElMessage.success('更新成功')
    } else {
      await createKnowledge(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false }
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
    await deleteKnowledge(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) { /* cancelled */ }
}

async function handleToggleTop(row: any) {
  try {
    await topKnowledge(row.id)
    ElMessage.success(row.isTop ? '已取消置顶' : '已置顶')
    fetchData()
  } catch (e: any) { ElMessage.error(e.message || '操作失败') }
}

onMounted(() => { fetchCategories(); fetchData() })
</script>
