<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索质检" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增质检</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="inspectionNo" label="质检单号" width="130" />
      <el-table-column prop="productName" label="产品名称" min-width="150" />
      <el-table-column prop="result" label="结果" width="80" />
      <el-table-column prop="inspector" label="检验员" width="100" />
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑质检' : '新增质检'" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="质检单号" prop="inspectionNo"><el-input v-model="form.inspectionNo" /></el-form-item>
        <el-form-item label="产品名称"><el-input v-model="form.productName" /></el-form-item>
        <el-form-item label="结果"><el-select v-model="form.result" style="width:100%"><el-option label="通过" value="pass" /><el-option label="未通过" value="fail" /><el-option label="待检" value="pending" /></el-select></el-form-item>
        <el-form-item label="检验员"><el-input v-model="form.inspector" /></el-form-item>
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
import { getInspectionPage, createInspection, updateInspection, deleteInspection } from '@/api/modules/quality'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ id: null as any, inspectionNo: '', productName: '', result: 'pending', inspector: '', remark: '' })
const rules = { inspectionNo: [{ required: true, message: '请输入单号', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getInspectionPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false } }
function resetQuery() { query.page = 1; query.keyword = ''; fetchData() }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.inspectionNo = row.inspectionNo; form.productName = row.productName; form.result = row.result; form.inspector = row.inspector; form.remark = row.remark || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.inspectionNo = ''; form.productName = ''; form.result = 'pending'; form.inspector = ''; form.remark = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updateInspection(form); ElMessage.success('更新成功') } else { await createInspection(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteInspection(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'inspectionNo', label: '单号' }, { prop: 'productName', label: '产品' }, { prop: 'result', label: '结果' }], '质检列表') }
onMounted(() => fetchData())
</script>
