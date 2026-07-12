<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索模具" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增模具</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="moldNo" label="模具编号" width="120" />
      <el-table-column prop="moldName" label="模具名称" min-width="150" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push('/mold/detail/' + row.id)">详情</el-button>
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>
    <Pagination v-model:page="query.page" v-model:size="query.size" :total="total" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑模具' : '新增模具'" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="模具编号" prop="moldNo"><el-input v-model="form.moldNo" /></el-form-item>
        <el-form-item label="模具名称" prop="moldName"><el-input v-model="form.moldName" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="form.status" style="width:100%"><el-option label="设计中" value="design" /><el-option label="制造中" value="manufacturing" /><el-option label="试模中" value="trial" /><el-option label="已完成" value="completed" /></el-select></el-form-item>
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
import { getMoldPage, createMold, updateMold, deleteMold } from '@/api/modules/mold'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ id: null as any, moldNo: '', moldName: '', status: 'design', description: '' })
const rules = { moldNo: [{ required: true, message: '请输入编号', trigger: 'blur' }], moldName: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getMoldPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false } }
function resetQuery() { query.page = 1; query.keyword = ''; fetchData() }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.moldNo = row.moldNo; form.moldName = row.moldName; form.status = row.status; form.description = row.description || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.moldNo = ''; form.moldName = ''; form.status = 'design'; form.description = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updateMold(form); ElMessage.success('更新成功') } else { await createMold(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteMold(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'moldNo', label: '编号' }, { prop: 'moldName', label: '名称' }, { prop: 'status', label: '状态' }], '模具列表') }
onMounted(() => fetchData())
</script>
