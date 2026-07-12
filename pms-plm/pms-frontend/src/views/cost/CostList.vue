<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索成本" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增成本</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="projectName" label="所属项目" min-width="150" />
      <el-table-column prop="costType" label="成本类型" width="100" />
      <el-table-column prop="budget" label="预算" width="120" />
      <el-table-column prop="actualCost" label="实际成本" width="120" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>
    <Pagination v-model:page="query.page" v-model:size="query.size" :total="total" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑成本' : '新增成本'" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属项目" prop="projectName"><el-input v-model="form.projectName" /></el-form-item>
        <el-form-item label="成本类型"><el-input v-model="form.costType" /></el-form-item>
        <el-form-item label="预算"><el-input-number v-model="form.budget" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="实际成本"><el-input-number v-model="form.actualCost" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getCostPage, createCost, updateCost, deleteCost } from '@/api/modules/cost'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ id: null as any, projectName: '', costType: '', budget: 0, actualCost: 0, remark: '' })
const rules = { projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getCostPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false } }
function resetQuery() { query.page = 1; query.keyword = ''; fetchData() }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.projectName = row.projectName; form.costType = row.costType; form.budget = row.budget; form.actualCost = row.actualCost; form.remark = row.remark || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.projectName = ''; form.costType = ''; form.budget = 0; form.actualCost = 0; form.remark = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updateCost(form); ElMessage.success('更新成功') } else { await createCost(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteCost(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'projectName', label: '项目' }, { prop: 'costType', label: '类型' }, { prop: 'budget', label: '预算' }, { prop: 'actualCost', label: '实际' }], '成本列表') }
onMounted(() => fetchData())
</script>
