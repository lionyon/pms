<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索项目" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
        <el-option label="进行中" value="in_progress" /><el-option label="已完成" value="completed" /><el-option label="未开始" value="not_started" />
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增项目</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="项目名称" min-width="180" />
      <el-table-column prop="status" label="状态" width="90" />
      <el-table-column prop="managerName" label="负责人" width="100" />
      <el-table-column prop="planStartDate" label="计划开始" width="110" />
      <el-table-column prop="planEndDate" label="计划结束" width="110" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push('/project/detail/' + row.id)">详情</el-button>
          <el-button size="small" @click="$router.push('/project/task-board/' + row.id)">看板</el-button>
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>
    <Pagination v-model:page="query.page" v-model:size="query.size" :total="total" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑项目' : '新增项目'" width="650px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="项目名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="项目状态"><el-select v-model="form.status" style="width:100%"><el-option label="未开始" value="not_started" /><el-option label="进行中" value="in_progress" /><el-option label="已完成" value="completed" /></el-select></el-form-item>
        <el-form-item label="计划开始"><el-date-picker v-model="form.planStartDate" type="date" style="width:100%" /></el-form-item>
        <el-form-item label="计划结束"><el-date-picker v-model="form.planEndDate" type="date" style="width:100%" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getProjectPage, createProject, updateProject, deleteProject } from '@/api/modules/project'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })
const form = reactive({ id: null as any, name: '', status: 'not_started', planStartDate: '', planEndDate: '', description: '' })
const rules = { name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }] }

async function fetchData() {
  loading.value = true
  try { const res: any = await getProjectPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false }
}
function resetQuery() { query.page = 1; query.keyword = ''; query.status = ''; fetchData() }
function openDialog(row?: any) {
  isEdit.value = !!row
  if (row) { form.id = row.id; form.name = row.name; form.status = row.status; form.planStartDate = row.planStartDate; form.planEndDate = row.planEndDate; form.description = row.description || '' }
  dialogVisible.value = true
}
function resetForm() { form.id = null; form.name = ''; form.status = 'not_started'; form.planStartDate = ''; form.planEndDate = ''; form.description = '' }
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false); if (!valid) return
  submitLoading.value = true
  try { if (isEdit.value) { await updateProject(form); ElMessage.success('更新成功') } else { await createProject(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false }
}
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteProject(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'name', label: '项目名称' }, { prop: 'status', label: '状态' }], '项目列表') }
onMounted(() => fetchData())
</script>
